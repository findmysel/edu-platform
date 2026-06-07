package com.edu.interactive.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.edu.common.exception.BusinessException;
import com.edu.common.result.ResultCode;
import com.edu.interactive.dto.QuizAnswerRequest;
import com.edu.interactive.dto.QuizCreateRequest;
import com.edu.interactive.dto.QuizResultResponse;
import com.edu.interactive.entity.Quiz;
import com.edu.interactive.entity.QuizAnswer;
import com.edu.interactive.entity.QuizQuestion;
import com.edu.interactive.mapper.QuizAnswerMapper;
import com.edu.interactive.mapper.QuizMapper;
import com.edu.interactive.mapper.QuizQuestionMapper;
import com.edu.interactive.service.QuizService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class QuizServiceImpl implements QuizService {

    private final QuizMapper quizMapper;
    private final QuizQuestionMapper questionMapper;
    private final QuizAnswerMapper answerMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Quiz createQuiz(Long teacherId, QuizCreateRequest request) {
        Quiz quiz = new Quiz();
        quiz.setRoomId(request.getRoomId());
        quiz.setTeacherId(teacherId);
        quiz.setTitle(request.getTitle());
        quiz.setStatus(0);
        quiz.setDuration(request.getDuration() != null ? request.getDuration() : 60);
        quiz.setParticipantCount(0);
        quizMapper.insert(quiz);

        if (request.getQuestions() != null) {
            int order = 1;
            for (QuizCreateRequest.QuestionItem item : request.getQuestions()) {
                QuizQuestion question = new QuizQuestion();
                question.setQuizId(quiz.getId());
                question.setContent(item.getContent());
                question.setType(item.getType());
                try {
                    question.setOptions(objectMapper.writeValueAsString(item.getOptions()));
                } catch (JsonProcessingException e) {
                    question.setOptions("[]");
                }
                question.setCorrectAnswer(item.getCorrectAnswer());
                question.setSortOrder(order++);
                questionMapper.insert(question);
            }
        }

        return quiz;
    }

    @Override
    public void submitAnswer(Long quizId, Long userId, String username, QuizAnswerRequest request) {
        Quiz quiz = quizMapper.selectById(quizId);
        if (quiz == null) {
            throw new BusinessException(ResultCode.QUIZ_NOT_FOUND);
        }
        if (quiz.getStatus() != 1) {
            throw new BusinessException("答题活动未开始或已结束");
        }

        // 检查是否已作答
        String redisKey = "quiz:answer:" + quizId + ":" + userId + ":" + request.getQuestionId();
        Boolean answered = redisTemplate.hasKey(redisKey);
        if (Boolean.TRUE.equals(answered)) {
            throw new BusinessException(ResultCode.QUIZ_ALREADY_ANSWERED);
        }

        QuizQuestion question = questionMapper.selectById(request.getQuestionId());
        if (question == null) {
            throw new BusinessException("题目不存在");
        }

        boolean correct = request.getAnswer().equalsIgnoreCase(question.getCorrectAnswer());

        QuizAnswer answer = new QuizAnswer();
        answer.setQuizId(quizId);
        answer.setQuestionId(request.getQuestionId());
        answer.setUserId(userId);
        answer.setUsername(username);
        answer.setAnswer(request.getAnswer());
        answer.setCorrect(correct);
        answerMapper.insert(answer);

        // 标记已答题
        redisTemplate.opsForValue().set(redisKey, "1", 1, TimeUnit.HOURS);
    }

    @Override
    public QuizResultResponse getQuizResult(Long quizId) {
        Quiz quiz = quizMapper.selectById(quizId);
        if (quiz == null) {
            throw new BusinessException(ResultCode.QUIZ_NOT_FOUND);
        }

        List<QuizQuestion> questions = questionMapper.selectList(
                new LambdaQueryWrapper<QuizQuestion>()
                        .eq(QuizQuestion::getQuizId, quizId)
                        .orderByAsc(QuizQuestion::getSortOrder));

        QuizResultResponse response = new QuizResultResponse();
        response.setQuizId(quizId);
        response.setTitle(quiz.getTitle());
        response.setTotalParticipants(quiz.getParticipantCount());

        List<QuizResultResponse.QuestionResult> results = new ArrayList<>();
        for (QuizQuestion question : questions) {
            QuizResultResponse.QuestionResult qr = new QuizResultResponse.QuestionResult();
            qr.setQuestionId(question.getId());
            qr.setContent(question.getContent());
            qr.setCorrectAnswer(question.getCorrectAnswer());

            long total = answerMapper.selectCount(
                    new LambdaQueryWrapper<QuizAnswer>().eq(QuizAnswer::getQuestionId, question.getId()));
            long correctCount = answerMapper.selectCount(
                    new LambdaQueryWrapper<QuizAnswer>()
                            .eq(QuizAnswer::getQuestionId, question.getId())
                            .eq(QuizAnswer::getCorrect, true));

            qr.setTotalAnswers((int) total);
            qr.setCorrectCount((int) correctCount);
            qr.setCorrectRate(total > 0 ? (double) correctCount / total * 100 : 0.0);
            results.add(qr);
        }

        response.setQuestionResults(results);
        return response;
    }

    @Override
    public void startQuiz(Long quizId, Long teacherId) {
        Quiz quiz = quizMapper.selectById(quizId);
        if (quiz == null) {
            throw new BusinessException(ResultCode.QUIZ_NOT_FOUND);
        }
        if (!quiz.getTeacherId().equals(teacherId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        quiz.setStatus(1);
        quizMapper.updateById(quiz);
    }

    @Override
    public void endQuiz(Long quizId, Long teacherId) {
        Quiz quiz = quizMapper.selectById(quizId);
        if (quiz == null) {
            throw new BusinessException(ResultCode.QUIZ_NOT_FOUND);
        }
        if (!quiz.getTeacherId().equals(teacherId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 统计参与人数
        long participants = answerMapper.selectCount(
                new LambdaQueryWrapper<QuizAnswer>()
                        .eq(QuizAnswer::getQuizId, quizId)
                        .groupBy(QuizAnswer::getUserId));
        quiz.setParticipantCount((int) participants);
        quiz.setStatus(2);
        quizMapper.updateById(quiz);
    }
}

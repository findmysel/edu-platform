package com.edu.interactive.service;

import com.edu.interactive.dto.QuizAnswerRequest;
import com.edu.interactive.dto.QuizCreateRequest;
import com.edu.interactive.dto.QuizResultResponse;
import com.edu.interactive.entity.Quiz;

public interface QuizService {

    Quiz createQuiz(Long teacherId, QuizCreateRequest request);

    void submitAnswer(Long quizId, Long userId, String username, QuizAnswerRequest request);

    QuizResultResponse getQuizResult(Long quizId);

    void startQuiz(Long quizId, Long teacherId);

    void endQuiz(Long quizId, Long teacherId);
}

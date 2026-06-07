package com.edu.interactive.controller;

import com.edu.common.result.Result;
import com.edu.interactive.dto.QuizAnswerRequest;
import com.edu.interactive.dto.QuizCreateRequest;
import com.edu.interactive.dto.QuizResultResponse;
import com.edu.interactive.entity.Quiz;
import com.edu.interactive.service.QuizService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/interactive/quiz")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    @PostMapping("/create")
    public Result<Quiz> createQuiz(
            @RequestHeader("X-User-Id") Long teacherId,
            @Valid @RequestBody QuizCreateRequest request) {
        return Result.success(quizService.createQuiz(teacherId, request));
    }

    @PostMapping("/{id}/start")
    public Result<Void> startQuiz(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long teacherId) {
        quizService.startQuiz(id, teacherId);
        return Result.success();
    }

    @PostMapping("/{id}/answer")
    public Result<Void> submitAnswer(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader("X-User-Name") String username,
            @Valid @RequestBody QuizAnswerRequest request) {
        quizService.submitAnswer(id, userId, username, request);
        return Result.success();
    }

    @GetMapping("/{id}/result")
    public Result<QuizResultResponse> getResult(@PathVariable Long id) {
        return Result.success(quizService.getQuizResult(id));
    }

    @PostMapping("/{id}/end")
    public Result<Void> endQuiz(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long teacherId) {
        quizService.endQuiz(id, teacherId);
        return Result.success();
    }
}

package com.edu.interactive.dto;

import lombok.Data;

import java.util.List;

@Data
public class QuizResultResponse {

    private Long quizId;
    private String title;
    private Integer totalParticipants;
    private List<QuestionResult> questionResults;

    @Data
    public static class QuestionResult {
        private Long questionId;
        private String content;
        private String correctAnswer;
        private Integer totalAnswers;
        private Integer correctCount;
        private Double correctRate;
    }
}

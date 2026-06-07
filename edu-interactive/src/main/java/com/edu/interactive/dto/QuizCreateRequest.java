package com.edu.interactive.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class QuizCreateRequest {

    @NotNull(message = "直播间ID不能为空")
    private Long roomId;

    @NotBlank(message = "答题标题不能为空")
    private String title;

    private Integer duration; // 答题时限（秒），默认60

    private List<QuestionItem> questions;

    @Data
    public static class QuestionItem {
        private String content;
        private Integer type; // 0-单选 1-多选 2-判断
        private List<String> options;
        private String correctAnswer;
    }
}

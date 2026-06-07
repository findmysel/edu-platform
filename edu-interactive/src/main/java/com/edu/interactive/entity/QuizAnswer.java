package com.edu.interactive.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.edu.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("quiz_answer")
public class QuizAnswer extends BaseEntity {

    private Long quizId;
    private Long questionId;
    private Long userId;
    private String username;
    private String answer;
    private Boolean correct;
}

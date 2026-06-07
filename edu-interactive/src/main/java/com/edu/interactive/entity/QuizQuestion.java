package com.edu.interactive.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.edu.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("quiz_question")
public class QuizQuestion extends BaseEntity {

    private Long quizId;
    private String content;
    private Integer type; // 0-单选 1-多选 2-判断
    private String options; // JSON格式选项 ["A.xxx","B.xxx","C.xxx","D.xxx"]
    private String correctAnswer; // 正确答案 "A" 或 "A,B"
    private Integer sortOrder;
}

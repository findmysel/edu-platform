package com.edu.analytics.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.edu.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("learning_record")
public class LearningRecord extends BaseEntity {

    private Long userId;
    private Long roomId;
    private Long watchDuration; // 观看时长（秒）
    private Integer interactionCount; // 互动次数
    private Integer quizCount; // 参与答题次数
    private Integer quizCorrectCount; // 答题正确次数
    private Integer type; // 0-直播 1-回放
}

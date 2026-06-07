package com.edu.interactive.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.edu.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("quiz")
public class Quiz extends BaseEntity {

    private Long roomId;
    private Long teacherId;
    private String title;
    private Integer status; // 0-未开始 1-进行中 2-已结束
    private Integer duration; // 答题时限（秒）
    private Integer participantCount;
}

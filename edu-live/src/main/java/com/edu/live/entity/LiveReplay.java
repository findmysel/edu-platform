package com.edu.live.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.edu.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("live_replay")
public class LiveReplay extends BaseEntity {

    private Long roomId;
    private String title;
    private String videoUrl;
    private Long duration; // 时长（秒）
    private Long fileSize;
    private Integer viewCount;
}

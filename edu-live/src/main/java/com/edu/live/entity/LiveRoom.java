package com.edu.live.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.edu.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("live_room")
public class LiveRoom extends BaseEntity {

    private String title;
    private String description;
    private String coverUrl;
    private Long teacherId;
    private String teacherName;
    private Integer status; // 0-未开始 1-直播中 2-已结束
    private String streamKey;
    private String pushUrl;
    private String pullUrl;
    private LocalDateTime scheduledTime;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer viewerCount;
    private Integer maxViewerCount;
    private String categoryId;
}

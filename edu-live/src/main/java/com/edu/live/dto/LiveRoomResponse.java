package com.edu.live.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LiveRoomResponse {

    private Long id;
    private String title;
    private String description;
    private String coverUrl;
    private Long teacherId;
    private String teacherName;
    private Integer status;
    private String pushUrl;
    private String pullUrl;
    private LocalDateTime scheduledTime;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer viewerCount;
    private Integer maxViewerCount;
    private String categoryId;
    private LocalDateTime createTime;
}

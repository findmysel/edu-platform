package com.edu.live.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LiveRoomCreateRequest {

    @NotBlank(message = "直播间标题不能为空")
    private String title;
    private String description;
    private String coverUrl;
    private LocalDateTime scheduledTime;
    private String categoryId;
}

package com.edu.resource.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.edu.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("resource")
public class Resource extends BaseEntity {

    private String title;
    private String description;
    private String fileUrl;
    private String fileName;
    private Long fileSize;
    private String fileType; // pdf, ppt, doc, mp4, jpg, png
    private Long uploaderId;
    private String uploaderName;
    private Long categoryId;
    private Integer downloadCount;
    private Integer viewCount;
    private Integer status; // 0-待审核 1-已通过 2-已拒绝
}

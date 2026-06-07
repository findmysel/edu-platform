package com.edu.resource.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.edu.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_behavior")
public class UserBehavior extends BaseEntity {

    private Long userId;
    private Long resourceId;
    private Integer behaviorType; // 0-浏览 1-下载 2-收藏
    private Integer score; // 行为评分: 浏览=1, 下载=3, 收藏=5
}

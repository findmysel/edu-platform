package com.edu.notification.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.edu.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("notification")
public class Notification extends BaseEntity {

    private Long userId;        // 接收者ID，null表示全体
    private String title;
    private String content;
    private Integer type;       // 0-系统公告 1-直播提醒 2-互动通知 3-资源审核
    private Integer isRead;     // 0-未读 1-已读
    private Long relatedId;     // 关联业务ID
}

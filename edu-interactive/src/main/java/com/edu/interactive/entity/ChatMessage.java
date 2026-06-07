package com.edu.interactive.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.edu.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("chat_message")
public class ChatMessage extends BaseEntity {

    private Long roomId;
    private Long userId;
    private String username;
    private String avatar;
    private String content;
    private Integer type; // 0-文字 1-表情 2-图片 3-系统消息
}

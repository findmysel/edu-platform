package com.edu.interactive.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.edu.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("discussion_group")
public class DiscussionGroup extends BaseEntity {

    private Long roomId;
    private String groupName;
    private Long creatorId;
    private Integer maxMembers;
    private Integer currentMembers;
    private Integer status; // 0-进行中 1-已结束
}

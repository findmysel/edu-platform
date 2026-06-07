package com.edu.interactive.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.edu.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mic_request")
public class MicRequest extends BaseEntity {

    private Long roomId;
    private Long userId;
    private String username;
    private Integer status; // 0-待审批 1-已同意 2-已拒绝 3-已结束
}

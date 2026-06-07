package com.edu.resource.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.edu.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("resource_category")
public class ResourceCategory extends BaseEntity {

    private String name;
    private Long parentId;
    private Integer sortOrder;
}

package com.edu.resource.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.resource.entity.Resource;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ResourceMapper extends BaseMapper<Resource> {
}

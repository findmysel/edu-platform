package com.edu.interactive.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.interactive.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
}

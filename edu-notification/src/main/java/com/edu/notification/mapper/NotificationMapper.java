package com.edu.notification.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.notification.entity.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {

    @Select("SELECT COUNT(*) FROM notification WHERE user_id = #{userId} AND is_read = 0 AND deleted = 0")
    Integer countUnreadByUserId(Long userId);
}

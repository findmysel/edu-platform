package com.edu.analytics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.analytics.entity.LearningRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface LearningRecordMapper extends BaseMapper<LearningRecord> {

    @Select("SELECT SUM(watch_duration) FROM learning_record WHERE user_id = #{userId}")
    Long sumWatchDurationByUserId(Long userId);

    @Select("SELECT COUNT(DISTINCT room_id) FROM learning_record WHERE user_id = #{userId}")
    Integer countLiveRoomsByUserId(Long userId);

    @Select("SELECT room_id, SUM(watch_duration) as total_duration FROM learning_record WHERE room_id = #{roomId} GROUP BY room_id")
    Map<String, Object> sumWatchDurationByRoomId(Long roomId);

    @Select("SELECT COUNT(DISTINCT user_id) FROM learning_record WHERE room_id = #{roomId}")
    Integer countViewersByRoomId(Long roomId);

    @Select("SELECT DATE(create_time) as date, COUNT(DISTINCT user_id) as dau FROM learning_record GROUP BY DATE(create_time) ORDER BY date DESC LIMIT #{days}")
    List<Map<String, Object>> getDailyActiveUsers(int days);
}

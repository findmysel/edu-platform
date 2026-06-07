package com.edu.resource.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.edu.resource.entity.UserBehavior;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserBehaviorMapper extends BaseMapper<UserBehavior> {

    @Select("SELECT resource_id, SUM(score) AS total_score FROM user_behavior WHERE user_id = #{userId} GROUP BY resource_id ORDER BY total_score DESC LIMIT #{limit}")
    List<Long> findTopResourceIdsByUserId(Long userId, int limit);

    @Select("SELECT DISTINCT user_id FROM user_behavior WHERE resource_id IN (SELECT resource_id FROM user_behavior WHERE user_id = #{userId}) AND user_id != #{userId} LIMIT #{limit}")
    List<Long> findSimilarUserIds(Long userId, int limit);
}

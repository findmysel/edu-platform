package com.edu.live.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.edu.common.constant.CommonConstants;
import com.edu.common.exception.BusinessException;
import com.edu.common.result.ResultCode;
import com.edu.live.dto.LiveRoomCreateRequest;
import com.edu.live.dto.LiveRoomResponse;
import com.edu.live.entity.LiveRoom;
import com.edu.live.mapper.LiveRoomMapper;
import com.edu.live.service.LiveRoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class LiveRoomServiceImpl extends ServiceImpl<LiveRoomMapper, LiveRoom> implements LiveRoomService {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String SRS_PUSH_BASE = "rtmp://localhost:1935/live/";
    private static final String SRS_PULL_FLV_BASE = "http://localhost:8080/live/";
    private static final String SRS_PULL_WEBRTC_BASE = "webrtc://localhost:1985/live/";

    @Override
    public LiveRoomResponse createRoom(Long teacherId, String teacherName, LiveRoomCreateRequest request) {
        LiveRoom room = new LiveRoom();
        room.setTitle(request.getTitle());
        room.setDescription(request.getDescription());
        room.setCoverUrl(request.getCoverUrl());
        room.setTeacherId(teacherId);
        room.setTeacherName(teacherName);
        room.setStatus(CommonConstants.LIVE_STATUS_NOT_STARTED);
        room.setScheduledTime(request.getScheduledTime());
        room.setCategoryId(request.getCategoryId());
        room.setViewerCount(0);
        room.setMaxViewerCount(0);

        // 生成唯一推流密钥
        String streamKey = UUID.randomUUID().toString().replace("-", "");
        room.setStreamKey(streamKey);
        room.setPushUrl(SRS_PUSH_BASE + streamKey);
        room.setPullUrl(SRS_PULL_FLV_BASE + streamKey + ".flv");

        this.save(room);

        LiveRoomResponse response = new LiveRoomResponse();
        BeanUtils.copyProperties(room, response);
        return response;
    }

    @Override
    public Page<LiveRoomResponse> getRoomList(Integer pageNum, Integer pageSize, Integer status, String keyword) {
        Page<LiveRoom> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<LiveRoom> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(LiveRoom::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(LiveRoom::getTitle, keyword)
                    .or().like(LiveRoom::getTeacherName, keyword));
        }
        wrapper.orderByDesc(LiveRoom::getCreateTime);

        Page<LiveRoom> roomPage = this.page(page, wrapper);

        Page<LiveRoomResponse> responsePage = new Page<>(roomPage.getCurrent(), roomPage.getSize(), roomPage.getTotal());
        responsePage.setRecords(roomPage.getRecords().stream().map(room -> {
            LiveRoomResponse response = new LiveRoomResponse();
            BeanUtils.copyProperties(room, response);
            return response;
        }).toList());

        return responsePage;
    }

    @Override
    public LiveRoomResponse getRoomDetail(Long roomId) {
        // 先从缓存获取
        String cacheKey = CommonConstants.REDIS_LIVE_ROOM + roomId;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof LiveRoomResponse) {
            return (LiveRoomResponse) cached;
        }

        LiveRoom room = this.getById(roomId);
        if (room == null) {
            throw new BusinessException(ResultCode.LIVE_ROOM_NOT_FOUND);
        }

        LiveRoomResponse response = new LiveRoomResponse();
        BeanUtils.copyProperties(room, response);

        // 如果正在直播，从Redis获取实时在线人数
        if (room.getStatus().equals(CommonConstants.LIVE_STATUS_LIVING)) {
            Object onlineCount = redisTemplate.opsForValue().get(CommonConstants.REDIS_LIVE_ONLINE + roomId);
            if (onlineCount != null) {
                response.setViewerCount(Integer.parseInt(onlineCount.toString()));
            }
        }

        redisTemplate.opsForValue().set(cacheKey, response, 5, TimeUnit.MINUTES);
        return response;
    }

    @Override
    public void updateRoom(Long roomId, Long teacherId, LiveRoomCreateRequest request) {
        LiveRoom room = this.getById(roomId);
        if (room == null) {
            throw new BusinessException(ResultCode.LIVE_ROOM_NOT_FOUND);
        }
        if (!room.getTeacherId().equals(teacherId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        if (room.getStatus().equals(CommonConstants.LIVE_STATUS_LIVING)) {
            throw new BusinessException("直播中不能修改直播间信息");
        }

        if (StringUtils.hasText(request.getTitle())) room.setTitle(request.getTitle());
        if (StringUtils.hasText(request.getDescription())) room.setDescription(request.getDescription());
        if (StringUtils.hasText(request.getCoverUrl())) room.setCoverUrl(request.getCoverUrl());
        if (request.getScheduledTime() != null) room.setScheduledTime(request.getScheduledTime());
        if (StringUtils.hasText(request.getCategoryId())) room.setCategoryId(request.getCategoryId());

        this.updateById(room);
        redisTemplate.delete(CommonConstants.REDIS_LIVE_ROOM + roomId);
    }

    @Override
    public void startLive(Long roomId, Long teacherId) {
        LiveRoom room = this.getById(roomId);
        if (room == null) {
            throw new BusinessException(ResultCode.LIVE_ROOM_NOT_FOUND);
        }
        if (!room.getTeacherId().equals(teacherId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        if (room.getStatus().equals(CommonConstants.LIVE_STATUS_LIVING)) {
            throw new BusinessException(ResultCode.LIVE_ROOM_ALREADY_STARTED);
        }

        room.setStatus(CommonConstants.LIVE_STATUS_LIVING);
        room.setStartTime(LocalDateTime.now());
        this.updateById(room);

        // 初始化在线人数
        redisTemplate.opsForValue().set(CommonConstants.REDIS_LIVE_ONLINE + roomId, 0);
        redisTemplate.delete(CommonConstants.REDIS_LIVE_ROOM + roomId);
    }

    @Override
    public void stopLive(Long roomId, Long teacherId) {
        LiveRoom room = this.getById(roomId);
        if (room == null) {
            throw new BusinessException(ResultCode.LIVE_ROOM_NOT_FOUND);
        }
        if (!room.getTeacherId().equals(teacherId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        if (!room.getStatus().equals(CommonConstants.LIVE_STATUS_LIVING)) {
            throw new BusinessException(ResultCode.LIVE_ROOM_NOT_STARTED);
        }

        room.setStatus(CommonConstants.LIVE_STATUS_ENDED);
        room.setEndTime(LocalDateTime.now());
        this.updateById(room);

        redisTemplate.delete(CommonConstants.REDIS_LIVE_ONLINE + roomId);
        redisTemplate.delete(CommonConstants.REDIS_LIVE_ROOM + roomId);
    }

    @Override
    public String getPushUrl(Long roomId, Long teacherId) {
        LiveRoom room = this.getById(roomId);
        if (room == null) {
            throw new BusinessException(ResultCode.LIVE_ROOM_NOT_FOUND);
        }
        if (!room.getTeacherId().equals(teacherId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        return room.getPushUrl();
    }

    @Override
    public String getPullUrl(Long roomId) {
        LiveRoom room = this.getById(roomId);
        if (room == null) {
            throw new BusinessException(ResultCode.LIVE_ROOM_NOT_FOUND);
        }
        return room.getPullUrl();
    }

    @Override
    public void deleteRoom(Long roomId, Long teacherId) {
        LiveRoom room = this.getById(roomId);
        if (room == null) {
            throw new BusinessException(ResultCode.LIVE_ROOM_NOT_FOUND);
        }
        if (!room.getTeacherId().equals(teacherId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        if (room.getStatus().equals(CommonConstants.LIVE_STATUS_LIVING)) {
            throw new BusinessException("直播中不能删除直播间");
        }

        this.removeById(roomId);
        redisTemplate.delete(CommonConstants.REDIS_LIVE_ROOM + roomId);
    }
}

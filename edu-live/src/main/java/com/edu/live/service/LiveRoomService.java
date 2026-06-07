package com.edu.live.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.edu.live.dto.LiveRoomCreateRequest;
import com.edu.live.dto.LiveRoomResponse;
import com.edu.live.entity.LiveRoom;

public interface LiveRoomService extends IService<LiveRoom> {

    LiveRoomResponse createRoom(Long teacherId, String teacherName, LiveRoomCreateRequest request);

    Page<LiveRoomResponse> getRoomList(Integer pageNum, Integer pageSize, Integer status, String keyword);

    LiveRoomResponse getRoomDetail(Long roomId);

    void updateRoom(Long roomId, Long teacherId, LiveRoomCreateRequest request);

    void startLive(Long roomId, Long teacherId);

    void stopLive(Long roomId, Long teacherId);

    String getPushUrl(Long roomId, Long teacherId);

    String getPullUrl(Long roomId);

    void deleteRoom(Long roomId, Long teacherId);
}

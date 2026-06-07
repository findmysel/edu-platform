package com.edu.live.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.common.result.Result;
import com.edu.live.dto.LiveRoomCreateRequest;
import com.edu.live.dto.LiveRoomResponse;
import com.edu.live.service.LiveRoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/live/room")
@RequiredArgsConstructor
public class LiveRoomController {

    private final LiveRoomService liveRoomService;

    @PostMapping("/create")
    public Result<LiveRoomResponse> createRoom(
            @RequestHeader("X-User-Id") Long teacherId,
            @RequestHeader("X-User-Name") String teacherName,
            @Valid @RequestBody LiveRoomCreateRequest request) {
        return Result.success(liveRoomService.createRoom(teacherId, teacherName, request));
    }

    @GetMapping("/list")
    public Result<Page<LiveRoomResponse>> getRoomList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        return Result.success(liveRoomService.getRoomList(pageNum, pageSize, status, keyword));
    }

    @GetMapping("/{id}")
    public Result<LiveRoomResponse> getRoomDetail(@PathVariable Long id) {
        return Result.success(liveRoomService.getRoomDetail(id));
    }

    @PutMapping("/{id}")
    public Result<Void> updateRoom(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long teacherId,
            @Valid @RequestBody LiveRoomCreateRequest request) {
        liveRoomService.updateRoom(id, teacherId, request);
        return Result.success();
    }

    @PostMapping("/{id}/start")
    public Result<Void> startLive(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long teacherId) {
        liveRoomService.startLive(id, teacherId);
        return Result.success();
    }

    @PostMapping("/{id}/stop")
    public Result<Void> stopLive(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long teacherId) {
        liveRoomService.stopLive(id, teacherId);
        return Result.success();
    }

    @GetMapping("/{id}/push-url")
    public Result<String> getPushUrl(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long teacherId) {
        return Result.success(liveRoomService.getPushUrl(id, teacherId));
    }

    @GetMapping("/{id}/pull-url")
    public Result<String> getPullUrl(@PathVariable Long id) {
        return Result.success(liveRoomService.getPullUrl(id));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteRoom(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long teacherId) {
        liveRoomService.deleteRoom(id, teacherId);
        return Result.success();
    }
}

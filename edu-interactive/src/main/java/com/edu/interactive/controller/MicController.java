package com.edu.interactive.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.edu.common.exception.BusinessException;
import com.edu.common.result.Result;
import com.edu.common.result.ResultCode;
import com.edu.interactive.entity.MicRequest;
import com.edu.interactive.mapper.MicRequestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interactive/mic")
@RequiredArgsConstructor
public class MicController {

    private final MicRequestMapper micRequestMapper;
    private static final int MAX_MIC_USERS = 16;

    @PostMapping("/apply")
    public Result<Void> applyMic(
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader("X-User-Name") String username,
            @RequestParam Long roomId) {
        // 检查连麦人数
        long activeCount = micRequestMapper.selectCount(
                new LambdaQueryWrapper<MicRequest>()
                        .eq(MicRequest::getRoomId, roomId)
                        .eq(MicRequest::getStatus, 1));
        if (activeCount >= MAX_MIC_USERS) {
            throw new BusinessException(ResultCode.MIC_REQUEST_LIMIT);
        }

        MicRequest request = new MicRequest();
        request.setRoomId(roomId);
        request.setUserId(userId);
        request.setUsername(username);
        request.setStatus(0);
        micRequestMapper.insert(request);
        return Result.success();
    }

    @PostMapping("/approve")
    public Result<Void> approveMic(@RequestParam Long requestId) {
        MicRequest request = micRequestMapper.selectById(requestId);
        if (request == null) {
            throw new BusinessException("连麦请求不存在");
        }
        request.setStatus(1);
        micRequestMapper.updateById(request);
        return Result.success();
    }

    @PostMapping("/reject")
    public Result<Void> rejectMic(@RequestParam Long requestId) {
        MicRequest request = micRequestMapper.selectById(requestId);
        if (request == null) {
            throw new BusinessException("连麦请求不存在");
        }
        request.setStatus(2);
        micRequestMapper.updateById(request);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<MicRequest>> getMicRequests(@RequestParam Long roomId) {
        List<MicRequest> requests = micRequestMapper.selectList(
                new LambdaQueryWrapper<MicRequest>()
                        .eq(MicRequest::getRoomId, roomId)
                        .orderByDesc(MicRequest::getCreateTime));
        return Result.success(requests);
    }
}

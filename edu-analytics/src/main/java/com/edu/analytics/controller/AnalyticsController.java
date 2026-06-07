package com.edu.analytics.controller;

import com.edu.analytics.entity.LearningRecord;
import com.edu.analytics.mapper.LearningRecordMapper;
import com.edu.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final LearningRecordMapper learningRecordMapper;

    @PostMapping("/track")
    public Result<Void> track(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody LearningRecord record) {
        record.setUserId(userId);
        learningRecordMapper.insert(record);
        return Result.success();
    }

    @GetMapping("/student/report")
    public Result<Map<String, Object>> studentReport(
            @RequestHeader("X-User-Id") Long userId) {
        Map<String, Object> report = new HashMap<>();
        report.put("totalWatchDuration", learningRecordMapper.sumWatchDurationByUserId(userId));
        report.put("totalLiveRooms", learningRecordMapper.countLiveRoomsByUserId(userId));
        return Result.success(report);
    }

    @GetMapping("/teacher/report")
    public Result<Map<String, Object>> teacherReport(
            @RequestHeader("X-User-Id") Long teacherId,
            @RequestParam Long roomId) {
        Map<String, Object> report = new HashMap<>();
        report.put("totalViewers", learningRecordMapper.countViewersByRoomId(roomId));
        report.put("watchStats", learningRecordMapper.sumWatchDurationByRoomId(roomId));
        return Result.success(report);
    }

    @GetMapping("/admin/overview")
    public Result<Map<String, Object>> adminOverview() {
        Map<String, Object> overview = new HashMap<>();
        overview.put("dauList", learningRecordMapper.getDailyActiveUsers(30));
        return Result.success(overview);
    }

    @GetMapping("/live/{id}/stats")
    public Result<Map<String, Object>> liveStats(@PathVariable Long id) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalViewers", learningRecordMapper.countViewersByRoomId(id));
        stats.put("watchStats", learningRecordMapper.sumWatchDurationByRoomId(id));
        return Result.success(stats);
    }
}

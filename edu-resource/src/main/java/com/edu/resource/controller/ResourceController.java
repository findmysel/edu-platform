package com.edu.resource.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.common.result.Result;
import com.edu.resource.entity.Resource;
import com.edu.resource.service.ResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/resource")
@RequiredArgsConstructor
public class ResourceController {

    private final ResourceService resourceService;

    @PostMapping("/upload")
    public Result<Resource> upload(
            @RequestHeader("X-User-Id") Long uploaderId,
            @RequestHeader("X-User-Name") String uploaderName,
            @RequestParam MultipartFile file,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) Long categoryId) {
        return Result.success(resourceService.uploadResource(uploaderId, uploaderName, file, title, description, categoryId));
    }

    @GetMapping("/list")
    public Result<Page<Resource>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String fileType) {
        return Result.success(resourceService.getResourceList(pageNum, pageSize, categoryId, keyword, fileType));
    }

    @GetMapping("/{id}")
    public Result<Resource> detail(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        return Result.success(resourceService.getResourceDetail(id, userId));
    }

    @GetMapping("/{id}/download")
    public Result<String> download(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        return Result.success(resourceService.getDownloadUrl(id, userId));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long uploaderId) {
        resourceService.deleteResource(id, uploaderId);
        return Result.success();
    }

    @PutMapping("/{id}/approve")
    public Result<Void> approve(
            @PathVariable Long id,
            @RequestParam Integer status) {
        resourceService.approveResource(id, status);
        return Result.success();
    }

    @GetMapping("/recommend")
    public Result<List<Resource>> recommend(
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(resourceService.getRecommendations(userId, limit));
    }

    @PostMapping("/behavior")
    public Result<Void> recordBehavior(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam Long resourceId,
            @RequestParam Integer behaviorType) {
        resourceService.recordBehavior(userId, resourceId, behaviorType);
        return Result.success();
    }
}

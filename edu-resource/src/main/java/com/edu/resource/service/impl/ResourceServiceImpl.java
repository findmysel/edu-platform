package com.edu.resource.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.edu.common.exception.BusinessException;
import com.edu.common.result.ResultCode;
import com.edu.resource.entity.Resource;
import com.edu.resource.entity.UserBehavior;
import com.edu.resource.mapper.ResourceMapper;
import com.edu.resource.mapper.UserBehaviorMapper;
import com.edu.resource.service.MinioService;
import com.edu.resource.service.ResourceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResourceServiceImpl extends ServiceImpl<ResourceMapper, Resource> implements ResourceService {

    private final MinioService minioService;
    private final UserBehaviorMapper behaviorMapper;

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "application/pdf", "video/mp4", "image/jpeg", "image/png",
            "application/vnd.ms-powerpoint",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    @Override
    public Resource uploadResource(Long uploaderId, String uploaderName, MultipartFile file,
                                   String title, String description, Long categoryId) {
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new BusinessException(ResultCode.FILE_TYPE_NOT_SUPPORTED);
        }

        String extension = getExtension(file.getOriginalFilename());
        try {
            String fileUrl = minioService.uploadFile(file, "resources");

            Resource resource = new Resource();
            resource.setTitle(title);
            resource.setDescription(description);
            resource.setFileUrl(fileUrl);
            resource.setFileName(file.getOriginalFilename());
            resource.setFileSize(file.getSize());
            resource.setFileType(extension);
            resource.setUploaderId(uploaderId);
            resource.setUploaderName(uploaderName);
            resource.setCategoryId(categoryId);
            resource.setDownloadCount(0);
            resource.setViewCount(0);
            resource.setStatus(1); // 默认直接通过，可改为0待审核

            this.save(resource);
            return resource;
        } catch (Exception e) {
            log.error("文件上传失败", e);
            throw new BusinessException(ResultCode.UPLOAD_FAIL);
        }
    }

    @Override
    public Page<Resource> getResourceList(Integer pageNum, Integer pageSize,
                                          Long categoryId, String keyword, String fileType) {
        Page<Resource> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Resource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Resource::getStatus, 1);
        if (categoryId != null) wrapper.eq(Resource::getCategoryId, categoryId);
        if (StringUtils.hasText(fileType)) wrapper.eq(Resource::getFileType, fileType);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Resource::getTitle, keyword)
                    .or().like(Resource::getDescription, keyword));
        }
        wrapper.orderByDesc(Resource::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public Resource getResourceDetail(Long resourceId, Long userId) {
        Resource resource = this.getById(resourceId);
        if (resource == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        // 记录浏览行为
        if (userId != null) {
            recordBehavior(userId, resourceId, 0);
            resource.setViewCount(resource.getViewCount() + 1);
            this.updateById(resource);
        }
        return resource;
    }

    @Override
    public String getDownloadUrl(Long resourceId, Long userId) {
        Resource resource = this.getById(resourceId);
        if (resource == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        // 记录下载行为
        if (userId != null) {
            recordBehavior(userId, resourceId, 1);
            resource.setDownloadCount(resource.getDownloadCount() + 1);
            this.updateById(resource);
        }
        // 从fileUrl中提取objectName并生成下载链接
        return resource.getFileUrl();
    }

    @Override
    public void deleteResource(Long resourceId, Long uploaderId) {
        Resource resource = this.getById(resourceId);
        if (resource == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        if (!resource.getUploaderId().equals(uploaderId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        this.removeById(resourceId);
    }

    @Override
    public void approveResource(Long resourceId, Integer status) {
        Resource resource = this.getById(resourceId);
        if (resource == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        resource.setStatus(status);
        this.updateById(resource);
    }

    @Override
    public List<Resource> getRecommendations(Long userId, Integer limit) {
        if (userId == null) {
            // 未登录：返回下载量最多的资源
            return this.lambdaQuery()
                    .eq(Resource::getStatus, 1)
                    .orderByDesc(Resource::getDownloadCount)
                    .last("LIMIT " + limit)
                    .list();
        }

        // 协同过滤推荐：
        // 1. 找出与当前用户行为相似的其他用户
        List<Long> similarUserIds = behaviorMapper.findSimilarUserIds(userId, 20);
        if (similarUserIds.isEmpty()) {
            return this.lambdaQuery()
                    .eq(Resource::getStatus, 1)
                    .orderByDesc(Resource::getDownloadCount)
                    .last("LIMIT " + limit)
                    .list();
        }

        // 2. 获取当前用户已浏览/下载的资源ID
        List<Long> myResourceIds = behaviorMapper.findTopResourceIdsByUserId(userId, 100);

        // 3. 找出相似用户喜欢但当前用户未看过的资源
        LambdaQueryWrapper<UserBehavior> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(UserBehavior::getUserId, similarUserIds)
                .select(UserBehavior::getResourceId);
        List<Long> recommendIds = behaviorMapper.selectList(wrapper)
                .stream()
                .map(UserBehavior::getResourceId)
                .distinct()
                .filter(id -> !myResourceIds.contains(id))
                .limit(limit)
                .toList();

        if (recommendIds.isEmpty()) {
            return this.lambdaQuery()
                    .eq(Resource::getStatus, 1)
                    .orderByDesc(Resource::getDownloadCount)
                    .last("LIMIT " + limit)
                    .list();
        }

        return this.lambdaQuery()
                .eq(Resource::getStatus, 1)
                .in(Resource::getId, recommendIds)
                .list();
    }

    @Override
    public void recordBehavior(Long userId, Long resourceId, Integer behaviorType) {
        int score = switch (behaviorType) {
            case 0 -> 1; // 浏览
            case 1 -> 3; // 下载
            case 2 -> 5; // 收藏
            default -> 1;
        };
        UserBehavior behavior = new UserBehavior();
        behavior.setUserId(userId);
        behavior.setResourceId(resourceId);
        behavior.setBehaviorType(behaviorType);
        behavior.setScore(score);
        behaviorMapper.insert(behavior);
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) return "";
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }
}

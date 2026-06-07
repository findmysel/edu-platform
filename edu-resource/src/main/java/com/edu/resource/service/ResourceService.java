package com.edu.resource.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.edu.resource.entity.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ResourceService extends IService<Resource> {

    Resource uploadResource(Long uploaderId, String uploaderName, MultipartFile file, String title, String description, Long categoryId);

    Page<Resource> getResourceList(Integer pageNum, Integer pageSize, Long categoryId, String keyword, String fileType);

    Resource getResourceDetail(Long resourceId, Long userId);

    String getDownloadUrl(Long resourceId, Long userId);

    void deleteResource(Long resourceId, Long uploaderId);

    void approveResource(Long resourceId, Integer status);

    List<Resource> getRecommendations(Long userId, Integer limit);

    void recordBehavior(Long userId, Long resourceId, Integer behaviorType);
}

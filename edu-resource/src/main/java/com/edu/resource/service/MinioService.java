package com.edu.resource.service;

import com.edu.resource.config.MinioConfig;
import io.minio.*;
import io.minio.http.Method;
import io.minio.messages.Part;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class MinioService {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;

    public String uploadFile(MultipartFile file, String folder) throws Exception {
        ensureBucketExists();
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : "";
        String objectName = folder + "/" + UUID.randomUUID() + extension;

        minioClient.putObject(PutObjectArgs.builder()
                .bucket(minioConfig.getBucketName())
                .object(objectName)
                .stream(file.getInputStream(), file.getSize(), -1)
                .contentType(file.getContentType())
                .build());

        return getFileUrl(objectName);
    }

    /**
     * 初始化分片上传 - 返回一个唯一的 uploadId（用 UUID 模拟）
     * MinIO 8.x 不直接暴露分片上传初始化接口，此处改为返回一个临时 uploadId，
     * 分片数据暂存后由 completeMultipartUpload 统一合并上传。
     */
    public String initMultipartUpload(String objectName) throws Exception {
        ensureBucketExists();
        return UUID.randomUUID().toString();
    }

    /**
     * 上传分片 - 将分片数据写入临时对象
     */
    public String uploadPart(String objectName, String uploadId, int partNumber, InputStream inputStream, long size) throws Exception {
        String tempObjectName = objectName + "/_tmp/" + uploadId + "/" + partNumber;
        byte[] data = inputStream.readAllBytes();
        minioClient.putObject(PutObjectArgs.builder()
                .bucket(minioConfig.getBucketName())
                .object(tempObjectName)
                .stream(new ByteArrayInputStream(data), data.length, -1)
                .build());
        // 返回分片号作为 etag 标识
        return String.valueOf(partNumber);
    }

    /**
     * 合并分片 - 使用 ComposeObject 将所有临时分片合并为最终文件
     */
    public String completeMultipartUpload(String objectName, String uploadId, List<Part> parts) throws Exception {
        List<ComposeSource> sources = new ArrayList<>();
        // 按分片号排序
        parts.sort(Comparator.comparingInt(Part::partNumber));
        for (Part part : parts) {
            String tempObjectName = objectName + "/_tmp/" + uploadId + "/" + part.partNumber();
            sources.add(ComposeSource.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(tempObjectName)
                    .build());
        }

        minioClient.composeObject(ComposeObjectArgs.builder()
                .bucket(minioConfig.getBucketName())
                .object(objectName)
                .sources(sources)
                .build());

        // 清理临时分片
        for (Part part : parts) {
            String tempObjectName = objectName + "/_tmp/" + uploadId + "/" + part.partNumber();
            try {
                minioClient.removeObject(RemoveObjectArgs.builder()
                        .bucket(minioConfig.getBucketName())
                        .object(tempObjectName)
                        .build());
            } catch (Exception e) {
                log.warn("清理临时分片失败: {}", tempObjectName);
            }
        }

        return getFileUrl(objectName);
    }

    public String getPresignedDownloadUrl(String objectName) throws Exception {
        Map<String, String> reqParams = new HashMap<>();
        reqParams.put("response-content-disposition", "attachment");
        return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                .bucket(minioConfig.getBucketName())
                .object(objectName)
                .method(Method.GET)
                .expiry(1, TimeUnit.HOURS)
                .extraQueryParams(reqParams)
                .build());
    }

    public void deleteFile(String objectName) throws Exception {
        minioClient.removeObject(RemoveObjectArgs.builder()
                .bucket(minioConfig.getBucketName())
                .object(objectName)
                .build());
    }

    private String getFileUrl(String objectName) throws Exception {
        return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                .bucket(minioConfig.getBucketName())
                .object(objectName)
                .method(Method.GET)
                .expiry(7, TimeUnit.DAYS)
                .build());
    }

    private void ensureBucketExists() throws Exception {
        boolean exists = minioClient.bucketExists(
                BucketExistsArgs.builder().bucket(minioConfig.getBucketName()).build());
        if (!exists) {
            minioClient.makeBucket(
                    MakeBucketArgs.builder().bucket(minioConfig.getBucketName()).build());
            log.info("创建MinIO Bucket: {}", minioConfig.getBucketName());
        }
    }
}

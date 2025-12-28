package com.im.core.service.impl;

import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.core.config.MinioConfig;
import com.im.core.dto.request.InitUploadRequest;
import com.im.core.dto.response.FileResponse;
import com.im.core.dto.response.InitUploadResponse;
import com.im.domain.entity.FileInfo;
import com.im.domain.mapper.FileMapper;
import com.im.core.service.FileService;
import io.minio.*;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 文件服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;
    private final FileMapper fileMapper;

    /**
     * 默认分片大小：5MB
     */
    private static final long DEFAULT_CHUNK_SIZE = 5 * 1024 * 1024;

    /**
     * 简单上传的最大文件大小：20MB
     */
    private static final long MAX_SIMPLE_UPLOAD_SIZE = 20 * 1024 * 1024;

    @PostConstruct
    public void init() {
        try {
            // 确保桶存在
            boolean bucketExists = minioClient.bucketExists(BucketExistsArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .build());
            if (!bucketExists) {
                minioClient.makeBucket(MakeBucketArgs.builder()
                        .bucket(minioConfig.getBucket())
                        .build());
                log.info("创建MinIO桶: {}", minioConfig.getBucket());
            }

            // 设置桶策略为公开读取，这样文件URL永不过期
            // 使用 MinIO 推荐的简化格式
            String publicReadPolicy = """
                {
                    "Version": "2012-10-17",
                    "Statement": [
                        {
                            "Effect": "Allow",
                            "Principal": "*",
                            "Action": ["s3:GetObject"],
                            "Resource": ["arn:aws:s3:::%s/*"]
                        }
                    ]
                }
                """.formatted(minioConfig.getBucket());

            minioClient.setBucketPolicy(SetBucketPolicyArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .config(publicReadPolicy)
                    .build());
            log.info("设置MinIO桶公开读取策略成功: {}", minioConfig.getBucket());
        } catch (Exception e) {
            log.error("初始化MinIO桶失败", e);
        }
    }

    @Override
    @Transactional
    public InitUploadResponse initUpload(Long userId, InitUploadRequest request) {
        // 1. 检查秒传
        if (request.getMd5() != null && !request.getMd5().isEmpty()) {
            FileInfo existingFile = fileMapper.findByMd5(request.getMd5());
            if (existingFile != null) {
                String url = getFileUrl(existingFile.getName());
                return InitUploadResponse.builder()
                        .fileId(existingFile.getId())
                        .fileName(existingFile.getName())
                        .uploaded(true)
                        .url(url)
                        .build();
            }
        }

        // 2. 计算分片信息
        long chunkSize = request.getChunkSize() != null ? request.getChunkSize() : DEFAULT_CHUNK_SIZE;
        int totalChunks = (int) Math.ceil((double) request.getFileSize() / chunkSize);

        // 3. 生成存储文件名
        String extension = getFileExtension(request.getFileName());
        String storageName = UUID.randomUUID().toString().replace("-", "") + extension;

        // 4. 创建文件记录
        FileInfo fileInfo = new FileInfo();
        fileInfo.setName(storageName);
        fileInfo.setOriginalName(request.getFileName());
        fileInfo.setSize(request.getFileSize());
        fileInfo.setType(request.getContentType());
        fileInfo.setPath(storageName);
        fileInfo.setBucket(minioConfig.getBucket());
        fileInfo.setUploaderId(userId);
        fileInfo.setStatus(FileInfo.STATUS_UPLOADING);
        fileInfo.setMd5(request.getMd5());
        fileInfo.setTotalChunks(totalChunks);
        fileInfo.setUploadedChunks(0);
        fileInfo.setCreatedAt(LocalDateTime.now());
        fileInfo.setUpdatedAt(LocalDateTime.now());
        fileMapper.insert(fileInfo);

        // 5. 生成分片上传的预签名URL
        List<String> uploadUrls = new ArrayList<>();
        for (int i = 0; i < totalChunks; i++) {
            String chunkName = storageName + ".part" + i;
            String url = generatePresignedUploadUrl(chunkName);
            uploadUrls.add(url);
        }

        return InitUploadResponse.builder()
                .fileId(fileInfo.getId())
                .fileName(storageName)
                .uploaded(false)
                .totalChunks(totalChunks)
                .uploadedChunks(new ArrayList<>())
                .uploadUrls(uploadUrls)
                .build();
    }

    @Override
    public void uploadChunk(Long fileId, Integer chunkIndex, byte[] data) {
        FileInfo fileInfo = fileMapper.selectById(fileId);
        if (fileInfo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文件不存在");
        }

        String chunkName = fileInfo.getName() + ".part" + chunkIndex;

        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .object(chunkName)
                    .stream(new ByteArrayInputStream(data), data.length, -1)
                    .build());

            // 更新已上传分片数
            fileInfo.setUploadedChunks(fileInfo.getUploadedChunks() + 1);
            fileInfo.setUpdatedAt(LocalDateTime.now());
            fileMapper.updateById(fileInfo);

            log.debug("上传分片成功: fileId={}, chunkIndex={}", fileId, chunkIndex);
        } catch (Exception e) {
            log.error("上传分片失败: fileId={}, chunkIndex={}", fileId, chunkIndex, e);
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "上传分片失败");
        }
    }

    @Override
    @Transactional
    public FileResponse mergeChunks(Long userId, Long fileId) {
        FileInfo fileInfo = fileMapper.selectById(fileId);
        if (fileInfo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文件不存在");
        }

        if (!fileInfo.getUploaderId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作此文件");
        }

        try {
            // 合并分片
            List<ComposeSource> sources = new ArrayList<>();
            for (int i = 0; i < fileInfo.getTotalChunks(); i++) {
                String chunkName = fileInfo.getName() + ".part" + i;
                sources.add(ComposeSource.builder()
                        .bucket(minioConfig.getBucket())
                        .object(chunkName)
                        .build());
            }

            minioClient.composeObject(ComposeObjectArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .object(fileInfo.getName())
                    .sources(sources)
                    .build());

            // 删除分片文件
            for (int i = 0; i < fileInfo.getTotalChunks(); i++) {
                String chunkName = fileInfo.getName() + ".part" + i;
                minioClient.removeObject(RemoveObjectArgs.builder()
                        .bucket(minioConfig.getBucket())
                        .object(chunkName)
                        .build());
            }

            // 更新文件状态
            fileInfo.setStatus(FileInfo.STATUS_UPLOADED);
            fileInfo.setUpdatedAt(LocalDateTime.now());
            fileMapper.updateById(fileInfo);

            String url = getFileUrl(fileInfo.getName());
            log.info("文件合并成功: fileId={}, fileName={}", fileId, fileInfo.getName());

            return FileResponse.fromEntity(fileInfo, url);
        } catch (Exception e) {
            fileInfo.setStatus(FileInfo.STATUS_FAILED);
            fileInfo.setUpdatedAt(LocalDateTime.now());
            fileMapper.updateById(fileInfo);

            log.error("合并分片失败: fileId={}", fileId, e);
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "合并分片失败");
        }
    }

    @Override
    @Transactional
    public FileResponse uploadFile(Long userId, MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "文件不能为空");
        }

        if (file.getSize() > MAX_SIMPLE_UPLOAD_SIZE) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "文件过大，请使用分片上传");
        }

        // 生成存储文件名
        String originalName = file.getOriginalFilename();
        String extension = getFileExtension(originalName);
        String storageName = UUID.randomUUID().toString().replace("-", "") + extension;

        try {
            // 上传到MinIO
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .object(storageName)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());

            // 保存文件记录
            FileInfo fileInfo = new FileInfo();
            fileInfo.setName(storageName);
            fileInfo.setOriginalName(originalName);
            fileInfo.setSize(file.getSize());
            fileInfo.setType(file.getContentType());
            fileInfo.setPath(storageName);
            fileInfo.setBucket(minioConfig.getBucket());
            fileInfo.setUploaderId(userId);
            fileInfo.setStatus(FileInfo.STATUS_UPLOADED);
            fileInfo.setCreatedAt(LocalDateTime.now());
            fileInfo.setUpdatedAt(LocalDateTime.now());
            fileMapper.insert(fileInfo);

            String url = getFileUrl(storageName);
            log.info("文件上传成功: fileId={}, fileName={}", fileInfo.getId(), storageName);

            return FileResponse.fromEntity(fileInfo, url);
        } catch (Exception e) {
            log.error("文件上传失败: fileName={}", originalName, e);
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "文件上传失败");
        }
    }

    @Override
    public FileResponse getFile(Long fileId) {
        FileInfo fileInfo = fileMapper.selectById(fileId);
        if (fileInfo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文件不存在");
        }
        String url = getFileUrl(fileInfo.getName());
        return FileResponse.fromEntity(fileInfo, url);
    }

    @Override
    public String getDownloadUrl(Long fileId) {
        FileInfo fileInfo = fileMapper.selectById(fileId);
        if (fileInfo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文件不存在");
        }

        try {
            return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .object(fileInfo.getName())
                    .method(Method.GET)
                    .expiry(minioConfig.getUrlExpiry(), TimeUnit.SECONDS)
                    .build());
        } catch (Exception e) {
            log.error("生成下载URL失败: fileId={}", fileId, e);
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "生成下载链接失败");
        }
    }

    @Override
    public String getPreviewUrl(Long fileId) {
        // 预览URL与下载URL相同，前端根据文件类型决定展示方式
        return getDownloadUrl(fileId);
    }

    @Override
    @Transactional
    public void deleteFile(Long userId, Long fileId) {
        FileInfo fileInfo = fileMapper.selectById(fileId);
        if (fileInfo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文件不存在");
        }

        if (!fileInfo.getUploaderId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权删除此文件");
        }

        try {
            // 从MinIO删除
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .object(fileInfo.getName())
                    .build());

            // 软删除记录
            fileInfo.setDeleted(true);
            fileInfo.setUpdatedAt(LocalDateTime.now());
            fileMapper.updateById(fileInfo);

            log.info("文件删除成功: fileId={}", fileId);
        } catch (Exception e) {
            log.error("文件删除失败: fileId={}", fileId, e);
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "文件删除失败");
        }
    }

    @Override
    public FileResponse checkFileExists(String md5) {
        if (md5 == null || md5.isEmpty()) {
            return null;
        }
        FileInfo fileInfo = fileMapper.findByMd5(md5);
        if (fileInfo != null) {
            String url = getFileUrl(fileInfo.getName());
            return FileResponse.fromEntity(fileInfo, url);
        }
        return null;
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf("."));
    }

    /**
     * 生成预签名上传URL
     */
    private String generatePresignedUploadUrl(String objectName) {
        try {
            return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .bucket(minioConfig.getBucket())
                    .object(objectName)
                    .method(Method.PUT)
                    .expiry(minioConfig.getUrlExpiry(), TimeUnit.SECONDS)
                    .build());
        } catch (Exception e) {
            log.error("生成上传URL失败: objectName={}", objectName, e);
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "生成上传链接失败");
        }
    }

    /**
     * 获取文件访问URL（公开URL，永不过期）
     */
    private String getFileUrl(String objectName) {
        // 使用公开的直接URL，格式: {publicUrl}/{bucket}/{objectName}
        // 由于设置了公开读取策略，这个URL永不过期
        return minioConfig.getPublicBaseUrl() + "/" + minioConfig.getBucket() + "/" + objectName;
    }
}

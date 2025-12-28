package com.im.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.im.admin.dto.request.FileQueryRequest;
import com.im.admin.dto.response.FileDetailResponse;
import com.im.admin.dto.response.FileStatsResponse;
import com.im.admin.service.AdminFileService;
import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.domain.entity.FileInfo;
import com.im.domain.entity.User;
import com.im.domain.mapper.FileMapper;
import com.im.domain.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 管理员文件服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminFileServiceImpl implements AdminFileService {

    private final FileMapper fileMapper;
    private final UserMapper userMapper;

    @Value("${minio.endpoint:http://localhost:9000}")
    private String minioEndpoint;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public IPage<FileDetailResponse> queryFiles(FileQueryRequest request) {
        Page<FileInfo> page = new Page<>(request.getPage(), request.getSize());

        LambdaQueryWrapper<FileInfo> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(request.getOriginalName())) {
            wrapper.like(FileInfo::getOriginalName, request.getOriginalName());
        }
        if (StringUtils.hasText(request.getType())) {
            wrapper.like(FileInfo::getType, request.getType());
        }
        if (request.getUploaderId() != null) {
            wrapper.eq(FileInfo::getUploaderId, request.getUploaderId());
        }
        if (StringUtils.hasText(request.getStatus())) {
            wrapper.eq(FileInfo::getStatus, request.getStatus());
        }
        if (StringUtils.hasText(request.getStartTime())) {
            wrapper.ge(FileInfo::getCreatedAt, LocalDateTime.parse(request.getStartTime(), FORMATTER));
        }
        if (StringUtils.hasText(request.getEndTime())) {
            wrapper.le(FileInfo::getCreatedAt, LocalDateTime.parse(request.getEndTime(), FORMATTER));
        }

        wrapper.orderByDesc(FileInfo::getCreatedAt);

        IPage<FileInfo> filePage = fileMapper.selectPage(page, wrapper);

        // 获取上传者用户名
        Set<Long> uploaderIds = filePage.getRecords().stream()
                .map(FileInfo::getUploaderId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());

        Map<Long, String> uploaderNames = new HashMap<>();
        if (!uploaderIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(uploaderIds);
            uploaderNames = users.stream()
                    .collect(Collectors.toMap(User::getId, User::getUsername));
        }

        final Map<Long, String> finalUploaderNames = uploaderNames;

        return filePage.convert(file -> toDetailResponse(file, finalUploaderNames));
    }

    @Override
    public FileDetailResponse getById(Long id) {
        FileInfo file = fileMapper.selectById(id);
        if (file == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文件不存在");
        }

        Map<Long, String> uploaderNames = new HashMap<>();
        if (file.getUploaderId() != null) {
            User user = userMapper.selectById(file.getUploaderId());
            if (user != null) {
                uploaderNames.put(user.getId(), user.getUsername());
            }
        }

        return toDetailResponse(file, uploaderNames);
    }

    @Override
    public void deleteFile(Long id) {
        FileInfo file = fileMapper.selectById(id);
        if (file == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文件不存在");
        }

        // 软删除
        fileMapper.deleteById(id);
        log.info("删除文件: id={}, name={}", id, file.getOriginalName());
    }

    @Override
    public FileStatsResponse getStats() {
        // 查询总文件数
        long totalFiles = fileMapper.selectCount(new LambdaQueryWrapper<FileInfo>()
                .eq(FileInfo::getStatus, FileInfo.STATUS_UPLOADED));

        // 查询总存储大小
        LambdaQueryWrapper<FileInfo> sizeWrapper = new LambdaQueryWrapper<>();
        sizeWrapper.eq(FileInfo::getStatus, FileInfo.STATUS_UPLOADED);
        sizeWrapper.select(FileInfo::getSize);
        List<FileInfo> files = fileMapper.selectList(sizeWrapper);
        long totalSize = files.stream()
                .filter(f -> f.getSize() != null)
                .mapToLong(FileInfo::getSize)
                .sum();

        // 查询今日上传数
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        long todayUploads = fileMapper.selectCount(new LambdaQueryWrapper<FileInfo>()
                .ge(FileInfo::getCreatedAt, todayStart));

        // 按类型统计
        LambdaQueryWrapper<FileInfo> typeWrapper = new LambdaQueryWrapper<>();
        typeWrapper.eq(FileInfo::getStatus, FileInfo.STATUS_UPLOADED);
        typeWrapper.select(FileInfo::getType);
        List<FileInfo> typeFiles = fileMapper.selectList(typeWrapper);

        Map<String, Long> byType = typeFiles.stream()
                .filter(f -> f.getType() != null)
                .collect(Collectors.groupingBy(
                        f -> getFileCategory(f.getType()),
                        Collectors.counting()
                ));

        return FileStatsResponse.builder()
                .totalFiles(totalFiles)
                .totalSize(totalSize)
                .todayUploads(todayUploads)
                .byType(byType)
                .build();
    }

    private FileDetailResponse toDetailResponse(FileInfo file, Map<Long, String> uploaderNames) {
        String previewUrl = null;
        if (file.getType() != null && file.getType().startsWith("image/")) {
            previewUrl = minioEndpoint + "/" + file.getBucket() + "/" + file.getPath();
        }

        return FileDetailResponse.builder()
                .id(file.getId())
                .name(file.getName())
                .originalName(file.getOriginalName())
                .size(file.getSize())
                .type(file.getType())
                .path(file.getPath())
                .bucket(file.getBucket())
                .uploaderId(file.getUploaderId())
                .uploaderName(file.getUploaderId() != null ? uploaderNames.get(file.getUploaderId()) : null)
                .status(file.getStatus())
                .createdAt(file.getCreatedAt())
                .previewUrl(previewUrl)
                .build();
    }

    /**
     * 根据 MIME 类型获取文件分类
     */
    private String getFileCategory(String mimeType) {
        if (mimeType.startsWith("image/")) return "image";
        if (mimeType.startsWith("video/")) return "video";
        if (mimeType.startsWith("audio/")) return "audio";
        if (mimeType.startsWith("application/pdf")) return "pdf";
        if (mimeType.contains("document") || mimeType.contains("word")) return "document";
        if (mimeType.contains("spreadsheet") || mimeType.contains("excel")) return "spreadsheet";
        if (mimeType.contains("presentation") || mimeType.contains("powerpoint")) return "presentation";
        if (mimeType.contains("zip") || mimeType.contains("rar") || mimeType.contains("compress")) return "archive";
        return "other";
    }
}

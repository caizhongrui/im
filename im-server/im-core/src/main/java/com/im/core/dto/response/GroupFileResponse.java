package com.im.core.dto.response;

import com.im.domain.entity.GroupFile;
import com.im.domain.entity.FileInfo;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 群组共享文件响应
 */
@Data
@Builder
public class GroupFileResponse {

    /**
     * 群文件记录ID
     */
    private Long id;

    /**
     * 群组ID
     */
    private Long groupId;

    /**
     * 文件ID
     */
    private Long fileId;

    /**
     * 上传者ID
     */
    private Long uploaderId;

    /**
     * 上传者昵称
     */
    private String uploaderName;

    /**
     * 上传者头像
     */
    private String uploaderAvatar;

    /**
     * 文件描述
     */
    private String description;

    /**
     * 下载次数
     */
    private Integer downloadCount;

    /**
     * 文件名（原始文件名）
     */
    private String fileName;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 文件类型（MIME类型）
     */
    private String fileType;

    /**
     * 文件下载URL
     */
    private String fileUrl;

    /**
     * 上传时间
     */
    private LocalDateTime createdAt;

    /**
     * 从实体转换（不含文件信息）
     */
    public static GroupFileResponse fromEntity(GroupFile groupFile) {
        return GroupFileResponse.builder()
                .id(groupFile.getId())
                .groupId(groupFile.getGroupId())
                .fileId(groupFile.getFileId())
                .uploaderId(groupFile.getUploaderId())
                .description(groupFile.getDescription())
                .downloadCount(groupFile.getDownloadCount())
                .createdAt(groupFile.getCreatedAt())
                .build();
    }

    /**
     * 从实体转换（含文件信息）
     */
    public static GroupFileResponse fromEntity(GroupFile groupFile, FileInfo fileInfo, String fileUrl) {
        GroupFileResponseBuilder builder = GroupFileResponse.builder()
                .id(groupFile.getId())
                .groupId(groupFile.getGroupId())
                .fileId(groupFile.getFileId())
                .uploaderId(groupFile.getUploaderId())
                .description(groupFile.getDescription())
                .downloadCount(groupFile.getDownloadCount())
                .createdAt(groupFile.getCreatedAt());

        if (fileInfo != null) {
            builder.fileName(fileInfo.getOriginalName())
                   .fileSize(fileInfo.getSize())
                   .fileType(fileInfo.getType())
                   .fileUrl(fileUrl);
        }

        return builder.build();
    }
}

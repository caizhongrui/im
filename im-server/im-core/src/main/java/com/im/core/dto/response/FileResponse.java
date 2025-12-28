package com.im.core.dto.response;

import com.im.domain.entity.FileInfo;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文件响应
 */
@Data
@Builder
public class FileResponse {

    private Long id;
    private String name;
    private String originalName;
    private Long size;
    private String type;
    private String url;
    private String status;
    private Long uploaderId;
    private LocalDateTime createdAt;

    /**
     * 从实体转换
     */
    public static FileResponse fromEntity(FileInfo file, String url) {
        return FileResponse.builder()
                .id(file.getId())
                .name(file.getName())
                .originalName(file.getOriginalName())
                .size(file.getSize())
                .type(file.getType())
                .url(url)
                .status(file.getStatus())
                .uploaderId(file.getUploaderId())
                .createdAt(file.getCreatedAt())
                .build();
    }
}

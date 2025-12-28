package com.im.core.dto.response;

import com.im.domain.entity.Project;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 项目响应
 */
@Data
@Builder
public class ProjectResponse {

    private Long id;
    private String name;
    private String description;
    private String status;
    private Long creatorId;
    private String creatorName;
    private Integer memberCount;
    private Long groupId;
    private Long conversationId;
    private LocalDateTime createdAt;

    /**
     * 从实体转换
     */
    public static ProjectResponse fromEntity(Project project) {
        return ProjectResponse.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .status(project.getStatus())
                .creatorId(project.getCreatorId())
                .createdAt(project.getCreatedAt())
                .build();
    }
}

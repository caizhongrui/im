package com.im.core.dto.response;

import com.im.domain.entity.Group;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 群组响应
 */
@Data
@Builder
public class GroupResponse {

    private Long id;
    private String name;
    private String avatar;
    private String description;
    private Long ownerId;
    private String ownerName;
    private String type;
    private Integer maxMembers;
    private Integer memberCount;
    private Long conversationId;
    private Long projectId;
    private LocalDateTime createdAt;

    /**
     * 从实体转换
     */
    public static GroupResponse fromEntity(Group group) {
        return GroupResponse.builder()
                .id(group.getId())
                .name(group.getName())
                .avatar(group.getAvatar())
                .description(group.getDescription())
                .ownerId(group.getOwnerId())
                .type(group.getType())
                .maxMembers(group.getMaxMembers())
                .conversationId(group.getConversationId())
                .projectId(group.getProjectId())
                .createdAt(group.getCreatedAt())
                .build();
    }
}

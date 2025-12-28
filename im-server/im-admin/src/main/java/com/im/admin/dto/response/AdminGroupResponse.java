package com.im.admin.dto.response;

import com.im.domain.entity.Group;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 管理员查看的群组详情响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminGroupResponse {

    private Long id;
    private String name;
    private String avatar;
    private String description;
    private Long ownerId;
    private String ownerName;
    private String type;
    private Integer maxMembers;
    private Integer memberCount;
    private Long projectId;
    private Long conversationId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * 消息数量
     */
    private Long messageCount;

    /**
     * 从实体转换
     */
    public static AdminGroupResponse fromEntity(Group group) {
        return AdminGroupResponse.builder()
                .id(group.getId())
                .name(group.getName())
                .avatar(group.getAvatar())
                .description(group.getDescription())
                .ownerId(group.getOwnerId())
                .type(group.getType())
                .maxMembers(group.getMaxMembers())
                .projectId(group.getProjectId())
                .conversationId(group.getConversationId())
                .createdAt(group.getCreatedAt())
                .updatedAt(group.getUpdatedAt())
                .build();
    }
}

package com.im.core.dto.response;

import com.im.core.entity.Conversation;
import com.im.core.entity.ConversationMember;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 会话响应
 */
@Data
@Builder
public class ConversationResponse {

    private Long id;
    private String type;
    private String name;
    private String avatar;
    private Long ownerId;
    private Long targetId;  // 私聊对方用户ID
    private Boolean online; // 私聊对方是否在线
    private Integer memberCount; // 群成员数量
    private List<String> memberAvatars; // 群成员头像列表（最多9个，用于生成群头像）
    private List<String> memberNames;   // 群成员昵称列表（用于搜索）
    private MessageResponse lastMessage;
    private LocalDateTime lastMessageTime;
    private Integer unreadCount;
    private Boolean isPinned;
    private Boolean isMuted;
    private LocalDateTime createdAt;

    /**
     * 从实体转换
     */
    public static ConversationResponse fromEntity(Conversation conversation, ConversationMember member) {
        return ConversationResponse.builder()
                .id(conversation.getId())
                .type(conversation.getType())
                .name(conversation.getName())
                .avatar(conversation.getAvatar())
                .ownerId(conversation.getOwnerId())
                .lastMessageTime(conversation.getLastMessageTime())
                .unreadCount(member != null ? member.getUnreadCount() : 0)
                .isPinned(member != null && Boolean.TRUE.equals(member.getIsPinned()))
                .isMuted(member != null && Boolean.TRUE.equals(member.getIsMuted()))
                .createdAt(conversation.getCreatedAt())
                .build();
    }

    /**
     * 从实体转换（包含对方用户信息）
     */
    public static ConversationResponse fromEntity(Conversation conversation, ConversationMember member, Long targetUserId, Boolean isOnline) {
        ConversationResponse response = fromEntity(conversation, member);
        response.setTargetId(targetUserId);
        response.setOnline(isOnline);
        return response;
    }
}

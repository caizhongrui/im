package com.im.core.service;

import com.im.core.dto.request.CreateConversationRequest;
import com.im.core.dto.response.ConversationResponse;
import com.im.domain.entity.Conversation;
import com.im.domain.entity.ConversationMember;

import java.util.List;

/**
 * 会话服务接口
 */
public interface ConversationService {

    /**
     * 创建会话
     */
    ConversationResponse createConversation(Long userId, CreateConversationRequest request);

    /**
     * 获取或创建私聊会话
     */
    ConversationResponse getOrCreatePrivateConversation(Long userId, Long targetUserId);

    /**
     * 创建群聊会话
     */
    ConversationResponse createGroupConversation(Long userId, String name, String avatar, List<Long> memberIds);

    /**
     * 获取会话详情
     */
    ConversationResponse getConversation(Long userId, Long conversationId);

    /**
     * 获取用户会话列表
     */
    List<ConversationResponse> getUserConversations(Long userId);

    /**
     * 更新会话最后一条消息
     */
    void updateLastMessage(Long conversationId, Long messageId);

    /**
     * 置顶/取消置顶会话
     */
    void pinConversation(Long userId, Long conversationId, boolean isPinned);

    /**
     * 静音/取消静音会话
     */
    void muteConversation(Long userId, Long conversationId, boolean isMuted);

    /**
     * 清空未读消息数
     */
    void clearUnreadCount(Long userId, Long conversationId, Long lastMessageId);

    /**
     * 删除会话（软删除，仅对当前用户生效）
     */
    void deleteConversation(Long userId, Long conversationId);

    /**
     * 获取会话成员列表
     */
    List<Long> getConversationMemberIds(Long conversationId);

    /**
     * 检查用户是否是会话成员
     */
    boolean isMember(Long userId, Long conversationId);

    /**
     * 获取用户在会话中的成员信息
     */
    ConversationMember getMember(Long userId, Long conversationId);

    /**
     * 增加会话未读数（排除发送者）
     */
    void incrementUnreadCount(Long conversationId, Long excludeUserId);
}

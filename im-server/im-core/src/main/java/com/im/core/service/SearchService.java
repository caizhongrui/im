package com.im.core.service;

import com.im.core.dto.request.SearchMessageRequest;
import com.im.core.dto.response.MessageReadResponse;
import com.im.core.dto.response.SearchResultResponse;
import com.im.core.search.MessageDocument;

import java.util.List;

/**
 * 搜索服务接口 - 消息存储和搜索（基于 ES）
 */
public interface SearchService {

    // ==================== 消息 CRUD ====================

    /**
     * 保存消息到 ES
     */
    MessageDocument saveMessage(MessageDocument message);

    /**
     * 根据 ID 获取消息
     */
    MessageDocument getMessageById(Long messageId);

    /**
     * 获取会话消息列表（分页）
     */
    List<MessageDocument> getConversationMessages(Long conversationId, Long beforeMessageId, int limit);

    /**
     * 更新消息（撤回等）
     */
    void updateMessage(Long messageId, String content, String status);

    /**
     * 删除消息
     */
    void deleteMessage(Long messageId);

    // ==================== 已读状态 ====================

    /**
     * 标记消息为已读
     */
    void markAsRead(Long messageId, Long userId, String nickname, String avatar);

    /**
     * 批量标记消息为已读
     */
    void batchMarkAsRead(List<Long> messageIds, Long userId, String nickname, String avatar);

    /**
     * 获取消息已读状态
     */
    MessageReadResponse getReadStatus(Long messageId, int totalMembers);

    // ==================== 搜索功能 ====================

    /**
     * 搜索消息
     */
    SearchResultResponse searchMessages(Long userId, SearchMessageRequest request);

    // ==================== 索引管理 ====================

    /**
     * 初始化索引（创建索引和映射）
     */
    void initIndex();

    /**
     * 重建全部索引
     */
    void rebuildIndex();

    // ==================== 管理后台统计 ====================

    /**
     * 统计消息总数
     */
    long countMessages();

    /**
     * 统计指定时间范围内的消息数
     */
    long countMessagesByTimeRange(String startTime, String endTime);

    /**
     * 按消息类型统计数量
     */
    java.util.Map<String, Long> countMessagesByType();

    /**
     * 查询消息列表（管理后台分页查询）
     * @param conversationId 会话ID（可选）
     * @param senderId 发送者ID（可选）
     * @param type 消息类型（可选）
     * @param keyword 关键词（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @param page 页码（从0开始）
     * @param size 每页大小
     * @return 消息列表和总数
     */
    AdminMessageQueryResult queryMessagesForAdmin(
            Long conversationId, Long senderId, String type, String keyword,
            String startTime, String endTime, int page, int size);

    /**
     * 批量删除消息
     */
    void batchDeleteMessages(List<Long> messageIds);

    /**
     * 管理后台消息查询结果
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    class AdminMessageQueryResult {
        private List<MessageDocument> messages;
        private long total;
    }
}

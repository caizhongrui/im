package com.im.core.service;

import com.im.core.dto.request.SearchMessageRequest;
import com.im.core.dto.response.SearchResultResponse;
import com.im.core.entity.Message;

/**
 * 搜索服务接口
 */
public interface SearchService {

    /**
     * 索引消息
     */
    void indexMessage(Message message, String senderName);

    /**
     * 批量索引消息
     */
    void indexMessages(java.util.List<Message> messages, java.util.Map<Long, String> senderNames);

    /**
     * 搜索消息
     */
    SearchResultResponse searchMessages(Long userId, SearchMessageRequest request);

    /**
     * 删除消息索引
     */
    void deleteMessageIndex(Long messageId);

    /**
     * 更新消息索引（如撤回时更新内容）
     */
    void updateMessageIndex(Message message);

    /**
     * 初始化索引（创建索引和映射）
     */
    void initIndex();

    /**
     * 重建全部索引
     */
    void rebuildIndex();
}

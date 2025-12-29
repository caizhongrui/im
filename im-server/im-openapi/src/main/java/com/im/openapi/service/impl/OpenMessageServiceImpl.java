package com.im.openapi.service.impl;

import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.core.dto.response.MessageResponse;
import com.im.core.search.MessageDocument;
import com.im.core.service.SearchService;
import com.im.openapi.service.OpenMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 开放平台 - 消息服务实现
 * 逻辑与管理端 AdminMessageService 保持一致
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OpenMessageServiceImpl implements OpenMessageService {

    private final SearchService searchService;

    @Override
    public List<MessageResponse> queryMessages(Long conversationId, Long senderId, String type,
                                                 String keyword, int page, int size) {
        // 使用 ES 查询
        SearchService.AdminMessageQueryResult result = searchService.queryMessagesForAdmin(
                conversationId,
                senderId,
                type,
                keyword,
                null,
                null,
                page - 1,  // 页码从1开始，ES从0开始
                size
        );

        return result.getMessages().stream()
                .map(this::toMessageResponse)
                .collect(Collectors.toList());
    }

    @Override
    public MessageResponse getMessageById(Long messageId) {
        MessageDocument message = searchService.getMessageById(messageId);
        if (message == null) {
            throw new BusinessException(ResultCode.MESSAGE_NOT_FOUND);
        }
        return toMessageResponse(message);
    }

    @Override
    public void deleteMessage(Long messageId, String reason) {
        MessageDocument message = searchService.getMessageById(messageId);
        if (message == null) {
            throw new BusinessException(ResultCode.MESSAGE_NOT_FOUND);
        }

        searchService.deleteMessage(messageId);
        log.info("开放API删除消息: messageId={}, reason={}", messageId, reason);
    }

    @Override
    public void batchDeleteMessages(List<Long> messageIds, String reason) {
        if (messageIds == null || messageIds.isEmpty()) {
            return;
        }

        searchService.batchDeleteMessages(messageIds);
        log.info("开放API批量删除消息: messageIds={}, reason={}", messageIds, reason);
    }

    /**
     * 转换为消息响应
     */
    private MessageResponse toMessageResponse(MessageDocument message) {
        return MessageResponse.builder()
                .id(message.getId())
                .conversationId(message.getConversationId())
                .senderId(message.getSenderId())
                .senderName(message.getSenderName())
                .senderAvatar(message.getSenderAvatar())
                .type(message.getType())
                .content(message.getContent())
                .replyToId(message.getReplyToId())
                .status(message.getStatus())
                .sendTime(message.getSendTime() != null
                        ? java.time.LocalDateTime.parse(message.getSendTime(),
                                java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                        : null)
                .build();
    }
}

package com.im.admin.service.impl;

import com.im.admin.dto.request.MessageQueryRequest;
import com.im.admin.dto.response.PageResponse;
import com.im.admin.service.AdminMessageService;
import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.core.dto.response.MessageResponse;
import com.im.core.search.MessageDocument;
import com.im.core.service.SearchService;
import com.im.core.service.SearchService.AdminMessageQueryResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理后台消息服务实现 - 基于 ES
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminMessageServiceImpl implements AdminMessageService {

    private final SearchService searchService;

    @Override
    public PageResponse<MessageResponse> queryMessages(MessageQueryRequest request) {
        // 转换时间格式
        String startTime = request.getStartTime() != null
                ? request.getStartTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                : null;
        String endTime = request.getEndTime() != null
                ? request.getEndTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                : null;

        // 查询 ES
        AdminMessageQueryResult result = searchService.queryMessagesForAdmin(
                request.getConversationId(),
                request.getSenderId(),
                request.getType(),
                request.getKeyword(),
                startTime,
                endTime,
                request.getPage() - 1,  // 页码从1开始，ES从0开始
                request.getSize()
        );

        // 转换为响应
        List<MessageResponse> list = result.getMessages().stream()
                .map(this::toMessageResponse)
                .collect(Collectors.toList());

        return PageResponse.of(list, result.getTotal(), request.getPage(), request.getSize());
    }

    @Override
    public MessageResponse getMessageDetail(Long messageId) {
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
        log.info("删除消息: messageId={}, reason={}", messageId, reason);
    }

    @Override
    public void batchDeleteMessages(List<Long> messageIds, String reason) {
        if (messageIds == null || messageIds.isEmpty()) {
            return;
        }

        searchService.batchDeleteMessages(messageIds);
        log.info("批量删除消息: messageIds={}, reason={}", messageIds, reason);
    }

    @Override
    public long countMessages() {
        return searchService.countMessages();
    }

    @Override
    public long countTodayMessages() {
        java.time.LocalDateTime todayStart = java.time.LocalDate.now().atStartOfDay();
        return searchService.countMessagesByTimeRange(
                todayStart.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                null
        );
    }

    @Override
    public Map<String, Long> getMessageTypeDistribution() {
        return searchService.countMessagesByType();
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
                        ? java.time.LocalDateTime.parse(message.getSendTime(), DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                        : null)
                .build();
    }
}

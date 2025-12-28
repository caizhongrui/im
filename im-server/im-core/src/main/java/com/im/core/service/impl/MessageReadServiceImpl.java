package com.im.core.service.impl;

import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.core.dto.request.MarkReadRequest;
import com.im.core.dto.response.MessageReadStatusResponse;
import com.im.domain.entity.ConversationMember;
import com.im.domain.entity.User;
import com.im.domain.mapper.ConversationMemberMapper;
import com.im.domain.mapper.UserMapper;
import com.im.core.search.MessageDocument;
import com.im.core.service.MessagePushService;
import com.im.core.service.MessageReadService;
import com.im.core.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 消息已读状态服务实现 - 基于 ES 存储
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageReadServiceImpl implements MessageReadService {

    private final SearchService searchService;
    private final ConversationMemberMapper conversationMemberMapper;
    private final UserMapper userMapper;
    private final MessagePushService messagePushService;

    @Override
    public void markAsRead(Long userId, MarkReadRequest request) {
        Long conversationId = request.getConversationId();

        // 验证用户是否是会话成员
        ConversationMember member = conversationMemberMapper.findByConversationAndUser(conversationId, userId);
        if (member == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该会话的成员");
        }

        List<Long> messageIds = request.getMessageIds();
        if (messageIds == null || messageIds.isEmpty()) {
            // 标记会话所有未读消息为已读
            markAllAsRead(userId, conversationId);
            return;
        }

        // 获取用户信息
        User user = userMapper.selectById(userId);
        String nickname = user != null ? user.getNickname() : null;
        String avatar = user != null ? user.getAvatar() : null;

        Long maxMessageId = member.getLastReadMessageId() != null ? member.getLastReadMessageId() : 0L;

        for (Long messageId : messageIds) {
            MessageDocument message = searchService.getMessageById(messageId);
            if (message != null && message.getConversationId().equals(conversationId)) {
                // 排除自己发送的消息，且未读过
                if (!message.getSenderId().equals(userId) && !message.isReadBy(userId)) {
                    // 更新 ES 中的已读状态
                    searchService.markAsRead(messageId, userId, nickname, avatar);

                    if (messageId > maxMessageId) {
                        maxMessageId = messageId;
                    }

                    // 推送已读回执给消息发送者
                    pushReadReceipt(message, userId);
                }
            }
        }

        // 更新最后已读消息ID
        if (maxMessageId > (member.getLastReadMessageId() != null ? member.getLastReadMessageId() : 0L)) {
            conversationMemberMapper.clearUnreadCount(conversationId, userId, maxMessageId);
        }

        log.info("标记消息已读: userId={}, conversationId={}, messageCount={}", userId, conversationId, messageIds.size());
    }

    @Override
    public void markAllAsRead(Long userId, Long conversationId) {
        // 验证用户是否是会话成员
        ConversationMember member = conversationMemberMapper.findByConversationAndUser(conversationId, userId);
        if (member == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该会话的成员");
        }

        // 获取用户信息
        User user = userMapper.selectById(userId);
        String nickname = user != null ? user.getNickname() : null;
        String avatar = user != null ? user.getAvatar() : null;

        // 从 ES 获取会话消息
        List<MessageDocument> messages = searchService.getConversationMessages(conversationId, null, 200);

        if (messages.isEmpty()) {
            return;
        }

        Long maxMessageId = member.getLastReadMessageId() != null ? member.getLastReadMessageId() : 0L;
        int readCount = 0;

        for (MessageDocument message : messages) {
            // 排除自己发送的消息，且未读过
            if (!message.getSenderId().equals(userId) && !message.isReadBy(userId)) {
                // 更新 ES 中的已读状态
                searchService.markAsRead(message.getId(), userId, nickname, avatar);

                if (message.getId() > maxMessageId) {
                    maxMessageId = message.getId();
                }

                // 推送已读回执
                pushReadReceipt(message, userId);
                readCount++;
            }
        }

        // 更新最后已读消息ID和未读数
        if (readCount > 0) {
            conversationMemberMapper.clearUnreadCount(conversationId, userId, maxMessageId);
        }

        log.info("标记会话所有消息已读: userId={}, conversationId={}, count={}", userId, conversationId, readCount);
    }

    @Override
    public MessageReadStatusResponse getReadStatus(Long userId, Long messageId) {
        MessageDocument message = searchService.getMessageById(messageId);
        if (message == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "消息不存在");
        }

        // 验证用户权限
        ConversationMember member = conversationMemberMapper.findByConversationAndUser(message.getConversationId(), userId);
        if (member == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该会话的成员");
        }

        return buildReadStatusResponse(message);
    }

    @Override
    public Map<Long, MessageReadStatusResponse> batchGetReadStatus(Long userId, List<Long> messageIds) {
        Map<Long, MessageReadStatusResponse> result = new HashMap<>();

        if (messageIds == null || messageIds.isEmpty()) {
            return result;
        }

        for (Long messageId : messageIds) {
            try {
                result.put(messageId, getReadStatus(userId, messageId));
            } catch (BusinessException e) {
                // 忽略无权限的消息
                log.debug("无法获取消息已读状态: messageId={}, error={}", messageId, e.getMessage());
            }
        }

        return result;
    }

    @Override
    public boolean isRead(Long userId, Long messageId) {
        MessageDocument message = searchService.getMessageById(messageId);
        return message != null && message.isReadBy(userId);
    }

    @Override
    public int getReadCount(Long messageId) {
        MessageDocument message = searchService.getMessageById(messageId);
        return message != null ? message.getReadCount() : 0;
    }

    /**
     * 构建已读状态响应
     */
    private MessageReadStatusResponse buildReadStatusResponse(MessageDocument message) {
        // 获取会话成员ID（不包括发送者）
        List<Long> memberIds = conversationMemberMapper.findMemberIdsByConversation(message.getConversationId());
        List<Long> otherMemberIds = memberIds.stream()
                .filter(id -> !id.equals(message.getSenderId()))
                .collect(Collectors.toList());
        int totalCount = otherMemberIds.size();

        // 从 ES 文档获取已读用户ID集合
        Set<Long> readUserIds = new HashSet<>();
        List<MessageReadStatusResponse.ReadUser> readUsers = new ArrayList<>();
        if (message.getReadBy() != null) {
            for (MessageDocument.ReadRecord record : message.getReadBy()) {
                readUserIds.add(record.getUserId());
                readUsers.add(MessageReadStatusResponse.ReadUser.builder()
                        .userId(record.getUserId())
                        .nickname(record.getNickname())
                        .avatar(record.getAvatar())
                        .readTime(parseReadTime(record.getReadTime()))
                        .build());
            }
        }

        // 计算未读用户ID列表
        List<Long> unreadUserIds = otherMemberIds.stream()
                .filter(id -> !readUserIds.contains(id))
                .collect(Collectors.toList());

        // 获取未读用户信息
        List<MessageReadStatusResponse.UnreadUser> unreadUsers = new ArrayList<>();
        if (!unreadUserIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(unreadUserIds);
            for (User user : users) {
                unreadUsers.add(MessageReadStatusResponse.UnreadUser.builder()
                        .userId(user.getId())
                        .nickname(user.getNickname())
                        .avatar(user.getAvatar())
                        .build());
            }
        }

        int readCount = readUsers.size();

        return MessageReadStatusResponse.builder()
                .messageId(message.getId())
                .readCount(readCount)
                .totalCount(totalCount)
                .allRead(readCount >= totalCount)
                .readUsers(readUsers)
                .unreadUsers(unreadUsers)
                .build();
    }

    /**
     * 解析已读时间
     */
    private java.time.LocalDateTime parseReadTime(String readTime) {
        if (readTime == null) return null;
        try {
            return java.time.LocalDateTime.parse(readTime, java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 推送已读回执给消息发送者
     */
    private void pushReadReceipt(MessageDocument message, Long readerId) {
        try {
            messagePushService.pushReadReceipt(
                    message.getConversationId(),
                    readerId,
                    message.getId(),
                    message.getSenderId()
            );
        } catch (Exception e) {
            log.warn("推送已读回执失败: messageId={}, error={}", message.getId(), e.getMessage());
        }
    }
}

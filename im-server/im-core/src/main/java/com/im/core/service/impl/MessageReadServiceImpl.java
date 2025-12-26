package com.im.core.service.impl;

import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.core.dto.request.MarkReadRequest;
import com.im.core.dto.response.MessageReadStatusResponse;
import com.im.core.entity.ConversationMember;
import com.im.core.entity.Message;
import com.im.core.entity.MessageRead;
import com.im.core.entity.User;
import com.im.core.mapper.ConversationMemberMapper;
import com.im.core.mapper.MessageMapper;
import com.im.core.mapper.MessageReadMapper;
import com.im.core.mapper.UserMapper;
import com.im.core.service.MessagePushService;
import com.im.core.service.MessageReadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 消息已读状态服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageReadServiceImpl implements MessageReadService {

    private final MessageReadMapper messageReadMapper;
    private final MessageMapper messageMapper;
    private final ConversationMemberMapper conversationMemberMapper;
    private final UserMapper userMapper;
    private final MessagePushService messagePushService;

    @Override
    @Transactional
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

        // 标记指定消息为已读
        LocalDateTime now = LocalDateTime.now();
        Long maxMessageId = 0L;

        for (Long messageId : messageIds) {
            if (!messageReadMapper.isRead(messageId, userId)) {
                Message message = messageMapper.selectById(messageId);
                if (message != null && message.getConversationId().equals(conversationId)) {
                    MessageRead read = new MessageRead();
                    read.setMessageId(messageId);
                    read.setUserId(userId);
                    read.setReadTime(now);
                    messageReadMapper.insert(read);

                    if (messageId > maxMessageId) {
                        maxMessageId = messageId;
                    }

                    // 推送已读回执给消息发送者
                    pushReadReceipt(message, userId);
                }
            }
        }

        // 更新最后已读消息ID
        if (maxMessageId > member.getLastReadMessageId()) {
            member.setLastReadMessageId(maxMessageId);
            member.setUnreadCount(0);
            conversationMemberMapper.updateById(member);
        }

        log.info("标记消息已读: userId={}, conversationId={}, messageCount={}", userId, conversationId, messageIds.size());
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId, Long conversationId) {
        // 验证用户是否是会话成员
        ConversationMember member = conversationMemberMapper.findByConversationAndUser(conversationId, userId);
        if (member == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该会话的成员");
        }

        // 获取用户在该会话中未读的消息
        List<Message> unreadMessages = messageMapper.findUnreadMessages(conversationId, userId, member.getLastReadMessageId());

        if (unreadMessages.isEmpty()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        Long maxMessageId = member.getLastReadMessageId();

        for (Message message : unreadMessages) {
            // 排除自己发送的消息
            if (!message.getSenderId().equals(userId) && !messageReadMapper.isRead(message.getId(), userId)) {
                MessageRead read = new MessageRead();
                read.setMessageId(message.getId());
                read.setUserId(userId);
                read.setReadTime(now);
                messageReadMapper.insert(read);

                if (message.getId() > maxMessageId) {
                    maxMessageId = message.getId();
                }

                // 推送已读回执
                pushReadReceipt(message, userId);
            }
        }

        // 更新最后已读消息ID和未读数
        member.setLastReadMessageId(maxMessageId);
        member.setUnreadCount(0);
        conversationMemberMapper.updateById(member);

        log.info("标记会话所有消息已读: userId={}, conversationId={}, count={}", userId, conversationId, unreadMessages.size());
    }

    @Override
    public MessageReadStatusResponse getReadStatus(Long userId, Long messageId) {
        Message message = messageMapper.selectById(messageId);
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
        return messageReadMapper.isRead(messageId, userId);
    }

    @Override
    public int getReadCount(Long messageId) {
        return messageReadMapper.countReadUsers(messageId);
    }

    /**
     * 构建已读状态响应
     */
    private MessageReadStatusResponse buildReadStatusResponse(Message message) {
        // 获取会话成员数（不包括发送者）
        List<Long> memberIds = conversationMemberMapper.findMemberIdsByConversation(message.getConversationId());
        int totalCount = (int) memberIds.stream()
                .filter(id -> !id.equals(message.getSenderId()))
                .count();

        // 获取已读用户ID列表
        List<Long> readUserIds = messageReadMapper.findReadUserIds(message.getId());
        int readCount = readUserIds.size();

        // 获取已读用户详情
        List<MessageReadStatusResponse.ReadUser> readUsers = new ArrayList<>();
        if (!readUserIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(readUserIds);
            Map<Long, User> userMap = users.stream()
                    .collect(Collectors.toMap(User::getId, u -> u));

            for (Long readUserId : readUserIds) {
                User user = userMap.get(readUserId);
                if (user != null) {
                    readUsers.add(MessageReadStatusResponse.ReadUser.builder()
                            .userId(user.getId())
                            .nickname(user.getNickname())
                            .avatar(user.getAvatar())
                            .build());
                }
            }
        }

        return MessageReadStatusResponse.builder()
                .messageId(message.getId())
                .readCount(readCount)
                .totalCount(totalCount)
                .allRead(readCount >= totalCount)
                .readUsers(readUsers)
                .build();
    }

    /**
     * 推送已读回执给消息发送者
     */
    private void pushReadReceipt(Message message, Long readerId) {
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

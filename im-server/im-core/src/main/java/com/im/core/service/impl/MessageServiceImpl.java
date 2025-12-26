package com.im.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.core.dto.request.SendMessageRequest;
import com.im.core.dto.response.MessageResponse;
import com.im.core.entity.ConversationMember;
import com.im.core.entity.Message;
import com.im.core.entity.User;
import com.im.core.mapper.ConversationMemberMapper;
import com.im.core.mapper.MessageMapper;
import com.im.core.mapper.UserMapper;
import com.im.core.service.ConversationService;
import com.im.core.service.MessagePushService;
import com.im.core.service.MessageService;
import com.im.core.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 消息服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final MessageMapper messageMapper;
    private final UserMapper userMapper;
    private final ConversationMemberMapper memberMapper;
    private final ConversationService conversationService;
    private final MessagePushService messagePushService;
    private final SearchService searchService;

    /**
     * 撤回时间限制（分钟）
     */
    private static final int REVOKE_TIME_LIMIT = 2;

    @Override
    @Transactional
    public MessageResponse sendMessage(Long senderId, SendMessageRequest request) {
        // 检查是否是会话成员
        if (!conversationService.isMember(senderId, request.getConversationId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该会话的成员");
        }

        // 验证消息类型
        if (!isValidMessageType(request.getType())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "不支持的消息类型");
        }

        // 创建消息
        Message message = new Message();
        message.setConversationId(request.getConversationId());
        message.setSenderId(senderId);
        message.setType(request.getType());
        message.setContent(request.getContent());
        message.setReplyToId(request.getReplyToId());
        message.setAtUserIds(request.getAtUserIds());
        message.setStatus(Message.STATUS_SENT);
        message.setSendTime(LocalDateTime.now());
        message.setCreatedAt(LocalDateTime.now());
        message.setUpdatedAt(LocalDateTime.now());

        messageMapper.insert(message);

        // 更新会话最后一条消息
        conversationService.updateLastMessage(request.getConversationId(), message.getId());

        // 增加其他成员的未读数
        memberMapper.incrementUnreadCount(request.getConversationId(), senderId);

        // 获取发送者信息
        User sender = userMapper.selectById(senderId);

        // 索引消息到 Elasticsearch（异步，不影响消息发送）
        try {
            searchService.indexMessage(message, sender != null ? sender.getNickname() : null);
        } catch (Exception e) {
            log.warn("索引消息到ES失败，不影响消息发送: messageId={}", message.getId(), e);
        }

        // 构建响应（包含回复消息信息）
        MessageResponse replyTo = null;
        if (request.getReplyToId() != null) {
            Message replyMessage = messageMapper.selectById(request.getReplyToId());
            if (replyMessage != null) {
                User replySender = userMapper.selectById(replyMessage.getSenderId());
                replyTo = MessageResponse.fromEntity(replyMessage,
                        replySender != null ? replySender.getNickname() : null,
                        replySender != null ? replySender.getAvatar() : null);
            }
        }

        MessageResponse response = MessageResponse.fromEntity(message,
                sender != null ? sender.getNickname() : null,
                sender != null ? sender.getAvatar() : null,
                replyTo);

        // 获取会话成员并推送消息
        List<Long> memberIds = conversationService.getConversationMemberIds(request.getConversationId());
        messagePushService.pushMessage(response, memberIds);

        log.info("消息发送成功: conversationId={}, messageId={}, senderId={}",
                request.getConversationId(), message.getId(), senderId);

        return response;
    }

    @Override
    public List<MessageResponse> getConversationMessages(Long userId, Long conversationId, Long beforeMessageId, int limit) {
        // 检查是否是会话成员
        if (!conversationService.isMember(userId, conversationId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该会话的成员");
        }

        LambdaQueryWrapper<Message> query = new LambdaQueryWrapper<>();
        query.eq(Message::getConversationId, conversationId)
                .eq(Message::getDeleted, 0)
                .ne(Message::getStatus, Message.STATUS_REVOKED);

        if (beforeMessageId != null) {
            query.lt(Message::getId, beforeMessageId);
        }

        query.orderByDesc(Message::getId)
                .last("LIMIT " + Math.min(limit, 100));

        List<Message> messages = messageMapper.selectList(query);

        if (messages.isEmpty()) {
            return new ArrayList<>();
        }

        // 批量获取发送者信息
        List<Long> senderIds = messages.stream()
                .map(Message::getSenderId)
                .distinct()
                .collect(Collectors.toList());
        List<User> senders = userMapper.selectBatchIds(senderIds);
        Map<Long, User> senderMap = senders.stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        // 获取回复消息
        List<Long> replyToIds = messages.stream()
                .map(Message::getReplyToId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, Message> replyMap = new java.util.HashMap<>();
        if (!replyToIds.isEmpty()) {
            List<Message> replyMessages = messageMapper.selectBatchIds(replyToIds);
            replyMap = replyMessages.stream()
                    .collect(Collectors.toMap(Message::getId, m -> m));
        }

        // 构建响应
        List<MessageResponse> result = new ArrayList<>();
        for (Message message : messages) {
            User sender = senderMap.get(message.getSenderId());
            MessageResponse replyTo = null;

            if (message.getReplyToId() != null && replyMap.containsKey(message.getReplyToId())) {
                Message replyMessage = replyMap.get(message.getReplyToId());
                User replySender = senderMap.get(replyMessage.getSenderId());
                if (replySender == null && replyMessage.getSenderId() != null) {
                    replySender = userMapper.selectById(replyMessage.getSenderId());
                }
                replyTo = MessageResponse.fromEntity(replyMessage,
                        replySender != null ? replySender.getNickname() : null,
                        replySender != null ? replySender.getAvatar() : null);
            }

            result.add(MessageResponse.fromEntity(message,
                    sender != null ? sender.getNickname() : null,
                    sender != null ? sender.getAvatar() : null,
                    replyTo));
        }

        // 按时间正序返回
        java.util.Collections.reverse(result);
        return result;
    }

    @Override
    public MessageResponse getMessage(Long userId, Long messageId) {
        Message message = messageMapper.selectById(messageId);
        if (message == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "消息不存在");
        }

        // 检查是否是会话成员
        if (!conversationService.isMember(userId, message.getConversationId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该会话的成员");
        }

        User sender = userMapper.selectById(message.getSenderId());
        MessageResponse replyTo = null;

        if (message.getReplyToId() != null) {
            Message replyMessage = messageMapper.selectById(message.getReplyToId());
            if (replyMessage != null) {
                User replySender = userMapper.selectById(replyMessage.getSenderId());
                replyTo = MessageResponse.fromEntity(replyMessage,
                        replySender != null ? replySender.getNickname() : null,
                        replySender != null ? replySender.getAvatar() : null);
            }
        }

        return MessageResponse.fromEntity(message,
                sender != null ? sender.getNickname() : null,
                sender != null ? sender.getAvatar() : null,
                replyTo);
    }

    @Override
    @Transactional
    public void revokeMessage(Long userId, Long messageId) {
        Message message = messageMapper.selectById(messageId);
        if (message == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "消息不存在");
        }

        // 只能撤回自己发送的消息
        if (!message.getSenderId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只能撤回自己发送的消息");
        }

        // 检查是否超过撤回时间限制
        LocalDateTime revokeDeadline = message.getSendTime().plusMinutes(REVOKE_TIME_LIMIT);
        if (LocalDateTime.now().isAfter(revokeDeadline)) {
            throw new BusinessException(ResultCode.OPERATION_NOT_ALLOWED, "消息发送超过" + REVOKE_TIME_LIMIT + "分钟，无法撤回");
        }

        // 更新消息状态
        message.setStatus(Message.STATUS_REVOKED);
        message.setContent("[消息已撤回]");
        message.setUpdatedAt(LocalDateTime.now());
        messageMapper.updateById(message);

        // 推送撤回通知
        List<Long> memberIds = conversationService.getConversationMemberIds(message.getConversationId());
        messagePushService.pushRevokeMessage(message.getConversationId(), messageId, memberIds);

        log.info("消息撤回成功: messageId={}, userId={}", messageId, userId);
    }

    @Override
    @Transactional
    public void deleteMessage(Long userId, Long messageId) {
        Message message = messageMapper.selectById(messageId);
        if (message == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "消息不存在");
        }

        // 检查是否是会话成员
        if (!conversationService.isMember(userId, message.getConversationId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该会话的成员");
        }

        // TODO: 实现用户级别的消息删除（需要额外的消息删除记录表）
        // 目前简单实现：如果是发送者则标记删除
        if (message.getSenderId().equals(userId)) {
            message.setDeleted(true);
            message.setUpdatedAt(LocalDateTime.now());
            messageMapper.updateById(message);
        }
    }

    @Override
    public List<MessageResponse> getUnreadMessages(Long userId, Long conversationId) {
        // 检查是否是会话成员
        ConversationMember member = conversationService.getMember(userId, conversationId);
        if (member == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该会话的成员");
        }

        LambdaQueryWrapper<Message> query = new LambdaQueryWrapper<>();
        query.eq(Message::getConversationId, conversationId)
                .eq(Message::getDeleted, 0)
                .ne(Message::getStatus, Message.STATUS_REVOKED);

        if (member.getLastReadMessageId() != null) {
            query.gt(Message::getId, member.getLastReadMessageId());
        }

        query.orderByAsc(Message::getId);

        List<Message> messages = messageMapper.selectList(query);

        if (messages.isEmpty()) {
            return new ArrayList<>();
        }

        // 批量获取发送者信息
        List<Long> senderIds = messages.stream()
                .map(Message::getSenderId)
                .distinct()
                .collect(Collectors.toList());
        List<User> senders = userMapper.selectBatchIds(senderIds);
        Map<Long, User> senderMap = senders.stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        return messages.stream()
                .map(message -> {
                    User sender = senderMap.get(message.getSenderId());
                    return MessageResponse.fromEntity(message,
                            sender != null ? sender.getNickname() : null,
                            sender != null ? sender.getAvatar() : null);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<MessageResponse> getMessagesByIds(Long userId, List<Long> messageIds) {
        if (messageIds == null || messageIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<Message> messages = messageMapper.selectBatchIds(messageIds);

        // 过滤用户无权访问的消息
        messages = messages.stream()
                .filter(m -> conversationService.isMember(userId, m.getConversationId()))
                .collect(Collectors.toList());

        if (messages.isEmpty()) {
            return new ArrayList<>();
        }

        // 批量获取发送者信息
        List<Long> senderIds = messages.stream()
                .map(Message::getSenderId)
                .distinct()
                .collect(Collectors.toList());
        List<User> senders = userMapper.selectBatchIds(senderIds);
        Map<Long, User> senderMap = senders.stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        return messages.stream()
                .map(message -> {
                    User sender = senderMap.get(message.getSenderId());
                    return MessageResponse.fromEntity(message,
                            sender != null ? sender.getNickname() : null,
                            sender != null ? sender.getAvatar() : null);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateMessageStatus(Long messageId, String status) {
        Message message = messageMapper.selectById(messageId);
        if (message != null) {
            message.setStatus(status);
            message.setUpdatedAt(LocalDateTime.now());
            messageMapper.updateById(message);
        }
    }

    /**
     * 验证消息类型
     */
    private boolean isValidMessageType(String type) {
        return Message.TYPE_TEXT.equals(type)
                || Message.TYPE_IMAGE.equals(type)
                || Message.TYPE_FILE.equals(type)
                || Message.TYPE_CODE.equals(type);
    }
}

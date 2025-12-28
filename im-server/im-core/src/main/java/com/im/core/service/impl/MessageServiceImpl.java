package com.im.core.service.impl;

import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.core.dto.request.ForwardMessageRequest;
import com.im.core.dto.request.SendMessageRequest;
import com.im.core.dto.response.MessageResponse;
import com.im.domain.entity.ConversationMember;
import com.im.domain.entity.User;
import com.im.domain.mapper.UserMapper;
import com.im.core.search.MessageDocument;
import com.im.core.service.ConversationService;
import com.im.core.service.MessagePushService;
import com.im.core.service.MessageService;
import com.im.core.service.SearchService;
import com.im.core.util.SnowflakeIdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 消息服务实现 - 基于 ES 存储
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final UserMapper userMapper;
    private final ConversationService conversationService;
    private final MessagePushService messagePushService;
    private final SearchService searchService;
    private final SnowflakeIdGenerator idGenerator;

    /**
     * 撤回时间限制（分钟）
     */
    private static final int REVOKE_TIME_LIMIT = 2;

    /**
     * 消息类型常量
     */
    private static final String TYPE_TEXT = "TEXT";
    private static final String TYPE_IMAGE = "IMAGE";
    private static final String TYPE_FILE = "FILE";
    private static final String TYPE_CODE = "CODE";
    private static final String TYPE_FORWARD = "FORWARD";

    /**
     * 消息状态常量
     */
    private static final String STATUS_SENT = "SENT";
    private static final String STATUS_REVOKED = "REVOKED";

    @Override
    public MessageResponse sendMessage(Long senderId, SendMessageRequest request) {
        // 检查是否是会话成员
        if (!conversationService.isMember(senderId, request.getConversationId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该会话的成员");
        }

        // 验证消息类型
        if (!isValidMessageType(request.getType())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "不支持的消息类型");
        }

        // 获取发送者信息
        User sender = userMapper.selectById(senderId);

        // 生成消息ID
        Long messageId = idGenerator.nextId();

        // 创建消息文档
        MessageDocument message = MessageDocument.create(
                messageId,
                request.getConversationId(),
                senderId,
                sender != null ? sender.getNickname() : null,
                sender != null ? sender.getAvatar() : null,
                request.getType(),
                request.getContent(),
                request.getReplyToId(),
                request.getAtUserIds()
        );

        // 保存到 ES
        searchService.saveMessage(message);

        // 更新会话最后一条消息
        conversationService.updateLastMessage(request.getConversationId(), messageId);

        // 增加其他成员的未读数
        conversationService.incrementUnreadCount(request.getConversationId(), senderId);

        // 构建响应（包含回复消息信息）
        MessageResponse replyTo = null;
        if (request.getReplyToId() != null) {
            MessageDocument replyDoc = searchService.getMessageById(request.getReplyToId());
            if (replyDoc != null) {
                replyTo = MessageResponse.fromDocument(replyDoc);
            }
        }

        MessageResponse response = MessageResponse.fromDocument(message, replyTo);

        // 获取会话成员并推送消息
        List<Long> memberIds = conversationService.getConversationMemberIds(request.getConversationId());
        messagePushService.pushMessage(response, memberIds);

        log.info("消息发送成功: conversationId={}, messageId={}, senderId={}",
                request.getConversationId(), messageId, senderId);

        return response;
    }

    @Override
    public List<MessageResponse> getConversationMessages(Long userId, Long conversationId, Long beforeMessageId, int limit) {
        // 检查是否是会话成员
        if (!conversationService.isMember(userId, conversationId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该会话的成员");
        }

        // 从 ES 获取消息
        List<MessageDocument> messages = searchService.getConversationMessages(conversationId, beforeMessageId, limit);

        if (messages.isEmpty()) {
            return new ArrayList<>();
        }

        // 获取回复消息
        List<Long> replyToIds = messages.stream()
                .map(MessageDocument::getReplyToId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, MessageDocument> replyMap = new java.util.HashMap<>();
        for (Long replyId : replyToIds) {
            MessageDocument replyDoc = searchService.getMessageById(replyId);
            if (replyDoc != null) {
                replyMap.put(replyId, replyDoc);
            }
        }

        // 构建响应
        List<MessageResponse> result = new ArrayList<>();
        for (MessageDocument doc : messages) {
            MessageResponse replyTo = null;
            if (doc.getReplyToId() != null && replyMap.containsKey(doc.getReplyToId())) {
                replyTo = MessageResponse.fromDocument(replyMap.get(doc.getReplyToId()));
            }
            result.add(MessageResponse.fromDocument(doc, replyTo));
        }

        return result;
    }

    @Override
    public MessageResponse getMessage(Long userId, Long messageId) {
        MessageDocument doc = searchService.getMessageById(messageId);
        if (doc == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "消息不存在");
        }

        // 检查是否是会话成员
        if (!conversationService.isMember(userId, doc.getConversationId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该会话的成员");
        }

        MessageResponse replyTo = null;
        if (doc.getReplyToId() != null) {
            MessageDocument replyDoc = searchService.getMessageById(doc.getReplyToId());
            if (replyDoc != null) {
                replyTo = MessageResponse.fromDocument(replyDoc);
            }
        }

        return MessageResponse.fromDocument(doc, replyTo);
    }

    @Override
    public void revokeMessage(Long userId, Long messageId) {
        MessageDocument doc = searchService.getMessageById(messageId);
        if (doc == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "消息不存在");
        }

        // 只能撤回自己发送的消息
        if (!doc.getSenderId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只能撤回自己发送的消息");
        }

        // 检查是否超过撤回时间限制
        LocalDateTime sendTime = parseDateTime(doc.getSendTime());
        if (sendTime != null) {
            long minutesPassed = ChronoUnit.MINUTES.between(sendTime, LocalDateTime.now());
            if (minutesPassed > REVOKE_TIME_LIMIT) {
                throw new BusinessException(ResultCode.OPERATION_NOT_ALLOWED,
                        "消息发送超过" + REVOKE_TIME_LIMIT + "分钟，无法撤回");
            }
        }

        // 直接删除消息
        searchService.deleteMessage(messageId);

        // 推送撤回通知
        List<Long> memberIds = conversationService.getConversationMemberIds(doc.getConversationId());
        messagePushService.pushRevokeMessage(doc.getConversationId(), messageId, memberIds);

        log.info("消息撤回成功: messageId={}, userId={}", messageId, userId);
    }

    @Override
    public void deleteMessage(Long userId, Long messageId) {
        MessageDocument doc = searchService.getMessageById(messageId);
        if (doc == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "消息不存在");
        }

        // 检查是否是会话成员
        if (!conversationService.isMember(userId, doc.getConversationId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该会话的成员");
        }

        // 只有发送者可以删除
        if (doc.getSenderId().equals(userId)) {
            searchService.deleteMessage(messageId);
        }
    }

    @Override
    public List<MessageResponse> getUnreadMessages(Long userId, Long conversationId) {
        // 检查是否是会话成员
        ConversationMember member = conversationService.getMember(userId, conversationId);
        if (member == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该会话的成员");
        }

        // 获取最近的消息（未读消息需要基于 lastReadMessageId 过滤）
        List<MessageDocument> messages = searchService.getConversationMessages(conversationId, null, 100);

        Long lastReadId = member.getLastReadMessageId();
        if (lastReadId != null) {
            messages = messages.stream()
                    .filter(m -> m.getId() > lastReadId)
                    .collect(Collectors.toList());
        }

        return messages.stream()
                .map(MessageResponse::fromDocument)
                .collect(Collectors.toList());
    }

    @Override
    public List<MessageResponse> getMessagesByIds(Long userId, List<Long> messageIds) {
        if (messageIds == null || messageIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<MessageResponse> result = new ArrayList<>();
        for (Long messageId : messageIds) {
            MessageDocument doc = searchService.getMessageById(messageId);
            if (doc != null && conversationService.isMember(userId, doc.getConversationId())) {
                result.add(MessageResponse.fromDocument(doc));
            }
        }

        return result;
    }

    @Override
    public void updateMessageStatus(Long messageId, String status) {
        searchService.updateMessage(messageId, null, status);
    }

    @Override
    public void markAsRead(Long userId, Long messageId) {
        MessageDocument doc = searchService.getMessageById(messageId);
        if (doc == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "消息不存在");
        }

        // 检查是否是会话成员
        if (!conversationService.isMember(userId, doc.getConversationId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该会话的成员");
        }

        // 不能标记自己发送的消息为已读
        if (doc.getSenderId().equals(userId)) {
            return;
        }

        // 获取用户信息
        User user = userMapper.selectById(userId);
        String nickname = user != null ? user.getNickname() : null;
        String avatar = user != null ? user.getAvatar() : null;

        // 标记已读
        searchService.markAsRead(messageId, userId, nickname, avatar);

        // 推送已读回执给消息发送者
        messagePushService.pushReadReceipt(doc.getConversationId(), userId, messageId, doc.getSenderId());
    }

    @Override
    public com.im.core.dto.response.MessageReadResponse getReadStatus(Long userId, Long messageId) {
        MessageDocument doc = searchService.getMessageById(messageId);
        if (doc == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "消息不存在");
        }

        // 检查是否是会话成员
        if (!conversationService.isMember(userId, doc.getConversationId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该会话的成员");
        }

        // 获取会话成员（排除发送者）
        List<Long> memberIds = conversationService.getConversationMemberIds(doc.getConversationId());
        List<Long> otherMemberIds = memberIds.stream()
                .filter(id -> !id.equals(doc.getSenderId()))
                .collect(Collectors.toList());
        int totalMembers = otherMemberIds.size();

        // 获取基础已读状态
        com.im.core.dto.response.MessageReadResponse response = searchService.getReadStatus(messageId, totalMembers);

        // 计算未读用户
        java.util.Set<Long> readUserIds = response.getReadUsers() != null
                ? response.getReadUsers().stream().map(r -> r.getUserId()).collect(Collectors.toSet())
                : new java.util.HashSet<>();

        List<Long> unreadUserIds = otherMemberIds.stream()
                .filter(id -> !readUserIds.contains(id))
                .collect(Collectors.toList());

        // 获取未读用户信息
        List<com.im.core.dto.response.MessageReadResponse.Unreader> unreadUsers = new ArrayList<>();
        if (!unreadUserIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(unreadUserIds);
            for (User user : users) {
                unreadUsers.add(com.im.core.dto.response.MessageReadResponse.Unreader.builder()
                        .userId(user.getId())
                        .nickname(user.getNickname())
                        .avatar(user.getAvatar())
                        .build());
            }
        }

        response.setUnreadUsers(unreadUsers);
        return response;
    }

    /**
     * 验证消息类型
     */
    private boolean isValidMessageType(String type) {
        return TYPE_TEXT.equals(type)
                || TYPE_IMAGE.equals(type)
                || TYPE_FILE.equals(type)
                || TYPE_CODE.equals(type)
                || TYPE_FORWARD.equals(type);
    }

    /**
     * 解析日期时间字符串
     */
    private LocalDateTime parseDateTime(String dateTime) {
        if (dateTime == null) return null;
        try {
            return LocalDateTime.parse(dateTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public List<MessageResponse> forwardMessages(Long userId, ForwardMessageRequest request) {
        List<MessageResponse> results = new ArrayList<>();

        // 获取要转发的消息
        List<MessageDocument> messagesToForward = new ArrayList<>();
        for (Long messageId : request.getMessageIds()) {
            MessageDocument doc = searchService.getMessageById(messageId);
            if (doc != null) {
                // 检查用户是否有权限访问该消息
                if (conversationService.isMember(userId, doc.getConversationId())) {
                    messagesToForward.add(doc);
                }
            }
        }

        if (messagesToForward.isEmpty()) {
            throw new BusinessException(ResultCode.NOT_FOUND, "没有找到可转发的消息");
        }

        // 获取发送者信息
        User sender = userMapper.selectById(userId);

        // 根据转发类型处理
        if (request.getForwardType() == ForwardMessageRequest.ForwardType.MERGE) {
            // 合并转发：创建一条 FORWARD 类型的消息
            String forwardContent = buildMergeForwardContent(messagesToForward);

            for (Long targetConvId : request.getTargetConversationIds()) {
                if (!conversationService.isMember(userId, targetConvId)) {
                    continue; // 跳过没有权限的会话
                }

                Long messageId = idGenerator.nextId();
                MessageDocument message = MessageDocument.create(
                        messageId,
                        targetConvId,
                        userId,
                        sender != null ? sender.getNickname() : null,
                        sender != null ? sender.getAvatar() : null,
                        TYPE_FORWARD,
                        forwardContent,
                        null,
                        null
                );

                searchService.saveMessage(message);
                conversationService.updateLastMessage(targetConvId, messageId);
                conversationService.incrementUnreadCount(targetConvId, userId);

                MessageResponse response = MessageResponse.fromDocument(message);
                results.add(response);

                // 推送消息
                List<Long> memberIds = conversationService.getConversationMemberIds(targetConvId);
                messagePushService.pushMessage(response, memberIds);
            }
        } else {
            // 逐条转发：每条消息单独发送
            for (Long targetConvId : request.getTargetConversationIds()) {
                if (!conversationService.isMember(userId, targetConvId)) {
                    continue;
                }

                for (MessageDocument originalMsg : messagesToForward) {
                    Long messageId = idGenerator.nextId();
                    MessageDocument message = MessageDocument.create(
                            messageId,
                            targetConvId,
                            userId,
                            sender != null ? sender.getNickname() : null,
                            sender != null ? sender.getAvatar() : null,
                            originalMsg.getType(),
                            originalMsg.getContent(),
                            null,
                            null
                    );

                    searchService.saveMessage(message);
                    conversationService.updateLastMessage(targetConvId, messageId);
                    conversationService.incrementUnreadCount(targetConvId, userId);

                    MessageResponse response = MessageResponse.fromDocument(message);
                    results.add(response);

                    // 推送消息
                    List<Long> memberIds = conversationService.getConversationMemberIds(targetConvId);
                    messagePushService.pushMessage(response, memberIds);
                }
            }
        }

        log.info("消息转发成功: userId={}, messageCount={}, targetCount={}, type={}",
                userId, request.getMessageIds().size(), request.getTargetConversationIds().size(),
                request.getForwardType());

        return results;
    }

    /**
     * 构建合并转发内容（JSON格式）
     */
    private String buildMergeForwardContent(List<MessageDocument> messages) {
        // 生成标题
        java.util.Set<String> senderNames = new java.util.LinkedHashSet<>();
        for (MessageDocument msg : messages) {
            if (msg.getSenderName() != null) {
                senderNames.add(msg.getSenderName());
            }
            if (senderNames.size() >= 2) break;
        }
        String title = String.join("和", senderNames) + "的聊天记录";

        // 构建消息列表
        List<Map<String, Object>> msgList = new ArrayList<>();
        for (MessageDocument msg : messages) {
            Map<String, Object> item = new java.util.LinkedHashMap<>();
            item.put("senderId", msg.getSenderId());
            item.put("senderName", msg.getSenderName());
            item.put("senderAvatar", msg.getSenderAvatar());
            item.put("type", msg.getType());
            item.put("content", msg.getContent());
            item.put("sendTime", msg.getSendTime());
            msgList.add(item);
        }

        // 构建最终 JSON
        Map<String, Object> forwardData = new java.util.LinkedHashMap<>();
        forwardData.put("title", title);
        forwardData.put("messages", msgList);

        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(forwardData);
        } catch (Exception e) {
            log.error("构建合并转发内容失败", e);
            return "{}";
        }
    }
}

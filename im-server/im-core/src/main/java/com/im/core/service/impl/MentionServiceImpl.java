package com.im.core.service.impl;

import com.im.core.dto.response.MessageResponse;
import com.im.core.entity.MentionRecord;
import com.im.core.entity.Message;
import com.im.core.entity.User;
import com.im.core.mapper.MentionRecordMapper;
import com.im.core.mapper.MessageMapper;
import com.im.core.mapper.UserMapper;
import com.im.core.service.ConversationService;
import com.im.core.service.MentionService;
import com.im.core.service.MessagePushService;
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
 * @提醒服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MentionServiceImpl implements MentionService {

    private final MentionRecordMapper mentionRecordMapper;
    private final MessageMapper messageMapper;
    private final UserMapper userMapper;
    private final ConversationService conversationService;
    private final MessagePushService messagePushService;

    @Override
    @Transactional
    public void processMentions(Long conversationId, Long messageId, Long senderId, List<Long> atUserIds) {
        if (atUserIds == null || atUserIds.isEmpty()) {
            return;
        }

        List<Long> targetUserIds = new ArrayList<>();

        // 处理@全体成员
        if (isAtAll(atUserIds)) {
            List<Long> memberIds = conversationService.getConversationMemberIds(conversationId);
            targetUserIds.addAll(memberIds);
            targetUserIds.remove(senderId); // 排除发送者
        } else {
            targetUserIds.addAll(atUserIds);
            targetUserIds.remove(senderId); // 排除发送者
        }

        // 创建@记录
        for (Long userId : targetUserIds) {
            MentionRecord record = new MentionRecord();
            record.setConversationId(conversationId);
            record.setMessageId(messageId);
            record.setMentionedUserId(userId);
            record.setSenderId(senderId);
            record.setIsRead(false);
            record.setCreatedAt(LocalDateTime.now());
            record.setUpdatedAt(LocalDateTime.now());
            mentionRecordMapper.insert(record);
        }

        // 推送@通知
        User sender = userMapper.selectById(senderId);
        String senderName = sender != null ? sender.getNickname() : "有人";

        messagePushService.pushSystemNotification(
                "@提醒",
                senderName + " 在群聊中提到了你",
                targetUserIds
        );

        log.debug("处理@提醒: messageId={}, atUserIds={}", messageId, targetUserIds);
    }

    @Override
    public List<MessageResponse> getMentionedMessages(Long userId, Long beforeMessageId, int limit) {
        List<Long> messageIds = mentionRecordMapper.findMentionedMessageIdsPaged(userId, beforeMessageId, limit);
        if (messageIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<Message> messages = messageMapper.selectBatchIds(messageIds);

        // 批量获取发送者信息
        List<Long> senderIds = messages.stream()
                .map(Message::getSenderId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, User> senderMap = userMapper.selectBatchIds(senderIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        // 按ID倒序排列
        messages.sort((a, b) -> b.getId().compareTo(a.getId()));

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
    public int getUnreadMentionCount(Long userId) {
        return mentionRecordMapper.countUnreadMentions(userId);
    }

    @Override
    @Transactional
    public void markMentionAsRead(Long userId, Long messageId) {
        mentionRecordMapper.markAsRead(userId, messageId);
    }

    @Override
    @Transactional
    public void markAllMentionsAsRead(Long userId) {
        mentionRecordMapper.markAllAsRead(userId);
    }

    @Override
    public boolean isAtAll(List<Long> atUserIds) {
        return atUserIds != null && atUserIds.contains(AT_ALL_ID);
    }
}

package com.im.admin.service.impl;

import com.im.admin.dto.request.MessageQueryRequest;
import com.im.admin.dto.response.PageResponse;
import com.im.admin.service.AdminMessageService;
import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.core.dto.response.MessageResponse;
import com.im.domain.entity.Conversation;
import com.im.domain.entity.ConversationMember;
import com.im.domain.entity.Group;
import com.im.domain.entity.User;
import com.im.domain.mapper.ConversationMapper;
import com.im.domain.mapper.ConversationMemberMapper;
import com.im.domain.mapper.GroupMapper;
import com.im.domain.mapper.UserMapper;
import com.im.core.search.MessageDocument;
import com.im.core.service.SearchService;
import com.im.core.service.SearchService.AdminMessageQueryResult;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 管理后台消息服务实现 - 基于 ES
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminMessageServiceImpl implements AdminMessageService {

    private final SearchService searchService;
    private final ConversationMapper conversationMapper;
    private final ConversationMemberMapper conversationMemberMapper;
    private final GroupMapper groupMapper;
    private final UserMapper userMapper;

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

        // 收集所有会话ID
        Set<Long> conversationIds = result.getMessages().stream()
                .map(MessageDocument::getConversationId)
                .collect(Collectors.toSet());

        // 批量查询会话信息
        Map<Long, Conversation> conversationMap = new HashMap<>();
        if (!conversationIds.isEmpty()) {
            List<Conversation> conversations = conversationMapper.selectBatchIds(conversationIds);
            conversationMap = conversations.stream()
                    .collect(Collectors.toMap(Conversation::getId, c -> c));
        }

        // 分离群聊和私聊会话
        Long senderId = request.getSenderId();
        Set<Long> privateConversationIds = new HashSet<>();
        Set<Long> groupConversationIds = new HashSet<>();

        for (Map.Entry<Long, Conversation> entry : conversationMap.entrySet()) {
            if (Conversation.TYPE_PRIVATE.equals(entry.getValue().getType())) {
                privateConversationIds.add(entry.getKey());
            } else if (Conversation.TYPE_GROUP.equals(entry.getValue().getType())
                    || Conversation.TYPE_PROJECT.equals(entry.getValue().getType())) {
                groupConversationIds.add(entry.getKey());
            }
        }

        // 批量查询群聊的群名称
        Map<Long, String> groupNameMap = new HashMap<>();
        if (!groupConversationIds.isEmpty()) {
            LambdaQueryWrapper<Group> groupWrapper = new LambdaQueryWrapper<>();
            groupWrapper.in(Group::getConversationId, groupConversationIds);
            List<Group> groups = groupMapper.selectList(groupWrapper);
            groupNameMap = groups.stream()
                    .collect(Collectors.toMap(Group::getConversationId, Group::getName));
        }

        // 批量查询私聊会话的接收者
        Map<Long, String> receiverNameMap = new HashMap<>();
        if (!privateConversationIds.isEmpty() && senderId != null) {
            // 批量查询会话成员（排除发送者）
            LambdaQueryWrapper<ConversationMember> memberWrapper = new LambdaQueryWrapper<>();
            memberWrapper.in(ConversationMember::getConversationId, privateConversationIds)
                         .ne(ConversationMember::getUserId, senderId);
            List<ConversationMember> members = conversationMemberMapper.selectList(memberWrapper);

            // 收集所有接收者用户ID
            Set<Long> receiverUserIds = members.stream()
                    .map(ConversationMember::getUserId)
                    .collect(Collectors.toSet());

            // 批量查询用户信息
            Map<Long, User> userMap = new HashMap<>();
            if (!receiverUserIds.isEmpty()) {
                List<User> users = userMapper.selectBatchIds(receiverUserIds);
                userMap = users.stream()
                        .collect(Collectors.toMap(User::getId, u -> u));
            }

            // 构建会话ID -> 接收者名称映射
            for (ConversationMember member : members) {
                User user = userMap.get(member.getUserId());
                if (user != null) {
                    String name = user.getNickname() != null ? user.getNickname() : user.getUsername();
                    receiverNameMap.put(member.getConversationId(), name);
                }
            }
        }

        // 转换为响应（带接收者信息）
        Map<Long, Conversation> finalConversationMap = conversationMap;
        Map<Long, String> finalReceiverNameMap = receiverNameMap;
        Map<Long, String> finalGroupNameMap = groupNameMap;
        List<MessageResponse> list = result.getMessages().stream()
                .map(msg -> toMessageResponseWithReceiverOptimized(msg, finalConversationMap, finalReceiverNameMap, finalGroupNameMap))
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

    /**
     * 转换为消息响应（包含接收者信息，优化版 - 使用预查询的映射）
     */
    private MessageResponse toMessageResponseWithReceiverOptimized(MessageDocument message,
                                                                    Map<Long, Conversation> conversationMap,
                                                                    Map<Long, String> receiverNameMap,
                                                                    Map<Long, String> groupNameMap) {
        MessageResponse response = toMessageResponse(message);

        Conversation conversation = conversationMap.get(message.getConversationId());
        if (conversation != null) {
            response.setConversationType(conversation.getType());

            if (Conversation.TYPE_GROUP.equals(conversation.getType())
                    || Conversation.TYPE_PROJECT.equals(conversation.getType())) {
                // 群聊：从 Group 表获取群名称
                String groupName = groupNameMap.get(message.getConversationId());
                response.setReceiverName(groupName != null ? groupName : conversation.getName());
            } else {
                // 私聊：从预查询的映射中获取接收者名称
                response.setReceiverName(receiverNameMap.get(message.getConversationId()));
            }
        }

        return response;
    }
}

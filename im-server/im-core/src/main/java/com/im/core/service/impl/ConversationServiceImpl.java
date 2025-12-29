package com.im.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.core.dto.request.CreateConversationRequest;
import com.im.core.dto.response.ConversationResponse;
import com.im.core.dto.response.MessageResponse;
import com.im.core.entity.Conversation;
import com.im.core.entity.ConversationMember;
import com.im.core.entity.User;
import com.im.core.mapper.ConversationMapper;
import com.im.core.mapper.ConversationMemberMapper;
import com.im.core.mapper.UserMapper;
import com.im.core.search.MessageDocument;
import com.im.core.service.ConversationService;
import com.im.core.service.OnlineStatusService;
import com.im.core.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 会话服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ConversationServiceImpl implements ConversationService {

    private final ConversationMapper conversationMapper;
    private final ConversationMemberMapper memberMapper;
    private final UserMapper userMapper;
    private final OnlineStatusService onlineStatusService;
    private final SearchService searchService;

    @Override
    @Transactional
    public ConversationResponse createConversation(Long userId, CreateConversationRequest request) {
        if (Conversation.TYPE_PRIVATE.equals(request.getType())) {
            if (request.getTargetUserId() == null) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "私聊需要指定目标用户");
            }
            return getOrCreatePrivateConversation(userId, request.getTargetUserId());
        } else if (Conversation.TYPE_GROUP.equals(request.getType())) {
            if (request.getName() == null || request.getName().isBlank()) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "群聊需要指定群名称");
            }
            if (request.getMemberIds() == null || request.getMemberIds().isEmpty()) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "群聊需要指定成员列表");
            }
            return createGroupConversation(userId, request.getName(), request.getAvatar(), request.getMemberIds());
        } else {
            throw new BusinessException(ResultCode.PARAM_ERROR, "不支持的会话类型");
        }
    }

    @Override
    @Transactional
    public ConversationResponse getOrCreatePrivateConversation(Long userId, Long targetUserId) {
        if (userId.equals(targetUserId)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "不能与自己创建私聊");
        }

        // 检查目标用户是否存在
        User targetUser = userMapper.selectById(targetUserId);
        if (targetUser == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND, "目标用户不存在");
        }

        // 查找已存在的私聊会话
        Conversation existing = conversationMapper.findPrivateConversation(userId, targetUserId);
        if (existing != null) {
            ConversationMember member = memberMapper.findByConversationAndUser(existing.getId(), userId);
            ConversationResponse response = ConversationResponse.fromEntity(existing, member);
            // 私聊会话名称和头像使用对方用户信息
            response.setName(targetUser.getNickname());
            response.setAvatar(targetUser.getAvatar());
            response.setTargetId(targetUserId);
            response.setOnline(onlineStatusService.isOnline(targetUserId));
            return response;
        }

        // 创建新的私聊会话
        Conversation conversation = new Conversation();
        conversation.setType(Conversation.TYPE_PRIVATE);
        conversation.setCreatedAt(LocalDateTime.now());
        conversation.setUpdatedAt(LocalDateTime.now());
        conversationMapper.insert(conversation);

        // 添加会话成员
        addMember(conversation.getId(), userId, ConversationMember.ROLE_MEMBER);
        addMember(conversation.getId(), targetUserId, ConversationMember.ROLE_MEMBER);

        ConversationMember member = memberMapper.findByConversationAndUser(conversation.getId(), userId);
        ConversationResponse response = ConversationResponse.fromEntity(conversation, member);
        response.setName(targetUser.getNickname());
        response.setAvatar(targetUser.getAvatar());
        response.setTargetId(targetUserId);
        response.setOnline(onlineStatusService.isOnline(targetUserId));
        return response;
    }

    @Override
    @Transactional
    public ConversationResponse createGroupConversation(Long userId, String name, String avatar, List<Long> memberIds) {
        // 创建群聊会话
        Conversation conversation = new Conversation();
        conversation.setType(Conversation.TYPE_GROUP);
        conversation.setName(name);
        conversation.setAvatar(avatar);
        conversation.setOwnerId(userId);
        conversation.setCreatedAt(LocalDateTime.now());
        conversation.setUpdatedAt(LocalDateTime.now());
        conversationMapper.insert(conversation);

        // 添加创建者为群主
        addMember(conversation.getId(), userId, ConversationMember.ROLE_OWNER);

        // 添加其他成员
        for (Long memberId : memberIds) {
            if (!memberId.equals(userId)) {
                addMember(conversation.getId(), memberId, ConversationMember.ROLE_MEMBER);
            }
        }

        ConversationMember member = memberMapper.findByConversationAndUser(conversation.getId(), userId);
        return ConversationResponse.fromEntity(conversation, member);
    }

    @Override
    public ConversationResponse getConversation(Long userId, Long conversationId) {
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "会话不存在");
        }

        ConversationMember member = memberMapper.findByConversationAndUser(conversationId, userId);
        if (member == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该会话的成员");
        }

        ConversationResponse response = ConversationResponse.fromEntity(conversation, member);

        // 私聊会话需要获取对方信息
        if (Conversation.TYPE_PRIVATE.equals(conversation.getType())) {
            List<Long> memberIds = memberMapper.findMemberIdsByConversation(conversationId);
            Long targetUserId = memberIds.stream()
                    .filter(id -> !id.equals(userId))
                    .findFirst()
                    .orElse(null);
            if (targetUserId != null) {
                User targetUser = userMapper.selectById(targetUserId);
                if (targetUser != null) {
                    response.setName(targetUser.getNickname());
                    response.setAvatar(targetUser.getAvatar());
                }
                // 设置对方用户ID和在线状态
                response.setTargetId(targetUserId);
                response.setOnline(onlineStatusService.isOnline(targetUserId));
            }
        } else if (Conversation.TYPE_GROUP.equals(conversation.getType())) {
            // 群聊设置成员数量、成员头像和成员名称
            List<Long> memberIds = memberMapper.findMemberIdsByConversation(conversationId);
            response.setMemberCount(memberIds.size());

            // 获取所有成员信息
            if (!memberIds.isEmpty()) {
                List<User> allMembers = userMapper.selectBatchIds(memberIds);
                // 头像最多9个
                List<String> avatars = allMembers.stream()
                        .limit(9)
                        .map(User::getAvatar)
                        .filter(avatar -> avatar != null && !avatar.isEmpty())
                        .collect(Collectors.toList());
                response.setMemberAvatars(avatars);
                // 名称全部返回用于搜索
                List<String> names = allMembers.stream()
                        .map(User::getNickname)
                        .filter(name -> name != null && !name.isEmpty())
                        .collect(Collectors.toList());
                response.setMemberNames(names);
            }
        }

        // 获取最后一条消息
        if (conversation.getLastMessageId() != null) {
            MessageDocument lastMessage = searchService.getMessageById(conversation.getLastMessageId());
            if (lastMessage != null) {
                response.setLastMessage(MessageResponse.fromDocument(lastMessage));
            }
        }

        return response;
    }

    @Override
    public List<ConversationResponse> getUserConversations(Long userId) {
        // 查询用户加入的所有会话
        LambdaQueryWrapper<ConversationMember> memberQuery = new LambdaQueryWrapper<>();
        memberQuery.eq(ConversationMember::getUserId, userId)
                .eq(ConversationMember::getDeleted, 0)
                .orderByDesc(ConversationMember::getIsPinned);

        List<ConversationMember> members = memberMapper.selectList(memberQuery);
        if (members.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> conversationIds = members.stream()
                .map(ConversationMember::getConversationId)
                .collect(Collectors.toList());

        // 批量查询会话信息
        List<Conversation> conversations = conversationMapper.selectBatchIds(conversationIds);

        // 按最后消息时间排序
        conversations.sort((a, b) -> {
            LocalDateTime timeA = a.getLastMessageTime();
            LocalDateTime timeB = b.getLastMessageTime();
            if (timeA == null && timeB == null) return 0;
            if (timeA == null) return 1;
            if (timeB == null) return -1;
            return timeB.compareTo(timeA);
        });

        // 构建响应列表
        List<ConversationResponse> result = new ArrayList<>();
        for (Conversation conversation : conversations) {
            ConversationMember member = members.stream()
                    .filter(m -> m.getConversationId().equals(conversation.getId()))
                    .findFirst()
                    .orElse(null);

            ConversationResponse response = ConversationResponse.fromEntity(conversation, member);

            // 私聊会话获取对方信息
            if (Conversation.TYPE_PRIVATE.equals(conversation.getType())) {
                List<Long> memberIds = memberMapper.findMemberIdsByConversation(conversation.getId());
                Long targetUserId = memberIds.stream()
                        .filter(id -> !id.equals(userId))
                        .findFirst()
                        .orElse(null);
                if (targetUserId != null) {
                    User targetUser = userMapper.selectById(targetUserId);
                    if (targetUser != null) {
                        response.setName(targetUser.getNickname());
                        response.setAvatar(targetUser.getAvatar());
                    }
                    // 设置对方用户ID和在线状态
                    response.setTargetId(targetUserId);
                    response.setOnline(onlineStatusService.isOnline(targetUserId));
                }
            } else if (Conversation.TYPE_GROUP.equals(conversation.getType())) {
                // 群聊设置成员数量、成员头像和成员名称
                List<Long> memberIds = memberMapper.findMemberIdsByConversation(conversation.getId());
                response.setMemberCount(memberIds.size());

                // 获取所有成员信息
                if (!memberIds.isEmpty()) {
                    List<User> allMembers = userMapper.selectBatchIds(memberIds);
                    // 头像最多9个
                    List<String> avatars = allMembers.stream()
                            .limit(9)
                            .map(User::getAvatar)
                            .filter(avatar -> avatar != null && !avatar.isEmpty())
                            .collect(Collectors.toList());
                    response.setMemberAvatars(avatars);
                    // 名称全部返回用于搜索
                    List<String> names = allMembers.stream()
                            .map(User::getNickname)
                            .filter(name -> name != null && !name.isEmpty())
                            .collect(Collectors.toList());
                    response.setMemberNames(names);
                }
            }

            // 获取最后一条消息
            if (conversation.getLastMessageId() != null) {
                MessageDocument lastMessage = searchService.getMessageById(conversation.getLastMessageId());
                if (lastMessage != null) {
                    response.setLastMessage(MessageResponse.fromDocument(lastMessage));
                }
            }

            result.add(response);
        }

        // 置顶会话排在前面
        result.sort((a, b) -> {
            if (Boolean.TRUE.equals(a.getIsPinned()) && !Boolean.TRUE.equals(b.getIsPinned())) {
                return -1;
            }
            if (!Boolean.TRUE.equals(a.getIsPinned()) && Boolean.TRUE.equals(b.getIsPinned())) {
                return 1;
            }
            return 0;
        });

        return result;
    }

    @Override
    @Transactional
    public void updateLastMessage(Long conversationId, Long messageId) {
        MessageDocument message = searchService.getMessageById(messageId);

        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation != null) {
            conversation.setLastMessageId(messageId);
            if (message != null && message.getSendTime() != null) {
                conversation.setLastMessageTime(LocalDateTime.parse(message.getSendTime()));
            } else {
                conversation.setLastMessageTime(LocalDateTime.now());
            }
            conversation.setUpdatedAt(LocalDateTime.now());
            conversationMapper.updateById(conversation);
        }
    }

    @Override
    @Transactional
    public void pinConversation(Long userId, Long conversationId, boolean isPinned) {
        ConversationMember member = memberMapper.findByConversationAndUser(conversationId, userId);
        if (member == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该会话的成员");
        }
        member.setIsPinned(isPinned);
        member.setUpdatedAt(LocalDateTime.now());
        memberMapper.updateById(member);
    }

    @Override
    @Transactional
    public void muteConversation(Long userId, Long conversationId, boolean isMuted) {
        ConversationMember member = memberMapper.findByConversationAndUser(conversationId, userId);
        if (member == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该会话的成员");
        }
        member.setIsMuted(isMuted);
        member.setUpdatedAt(LocalDateTime.now());
        memberMapper.updateById(member);
    }

    @Override
    @Transactional
    public void clearUnreadCount(Long userId, Long conversationId, Long lastMessageId) {
        memberMapper.clearUnreadCount(conversationId, userId, lastMessageId);
    }

    @Override
    @Transactional
    public void deleteConversation(Long userId, Long conversationId) {
        ConversationMember member = memberMapper.findByConversationAndUser(conversationId, userId);
        if (member == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该会话的成员");
        }
        member.setDeleted(true);
        member.setUpdatedAt(LocalDateTime.now());
        memberMapper.updateById(member);
    }

    @Override
    public List<Long> getConversationMemberIds(Long conversationId) {
        return memberMapper.findMemberIdsByConversation(conversationId);
    }

    @Override
    public boolean isMember(Long userId, Long conversationId) {
        ConversationMember member = memberMapper.findByConversationAndUser(conversationId, userId);
        return member != null;
    }

    @Override
    public ConversationMember getMember(Long userId, Long conversationId) {
        return memberMapper.findByConversationAndUser(conversationId, userId);
    }

    @Override
    public void incrementUnreadCount(Long conversationId, Long excludeUserId) {
        memberMapper.incrementUnreadCount(conversationId, excludeUserId);
    }

    /**
     * 添加会话成员
     */
    private void addMember(Long conversationId, Long userId, String role) {
        ConversationMember member = new ConversationMember();
        member.setConversationId(conversationId);
        member.setUserId(userId);
        member.setRole(role);
        member.setJoinTime(LocalDateTime.now());
        member.setUnreadCount(0);
        member.setIsPinned(false);
        member.setIsMuted(false);
        member.setCreatedAt(LocalDateTime.now());
        member.setUpdatedAt(LocalDateTime.now());
        memberMapper.insert(member);
    }
}

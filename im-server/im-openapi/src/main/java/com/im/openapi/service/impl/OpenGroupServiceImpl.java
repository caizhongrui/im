package com.im.openapi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.core.dto.response.GroupMemberResponse;
import com.im.core.dto.response.GroupResponse;
import com.im.core.entity.Conversation;
import com.im.core.entity.ConversationMember;
import com.im.core.entity.User;
import com.im.core.mapper.ConversationMapper;
import com.im.core.mapper.ConversationMemberMapper;
import com.im.core.mapper.UserMapper;
import com.im.core.service.GroupService;
import com.im.openapi.dto.response.OpenGroupResponse;
import com.im.openapi.service.OpenGroupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 开放平台 - 群组服务实现
 * 逻辑与管理端 AdminGroupService 保持一致
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OpenGroupServiceImpl implements OpenGroupService {

    private final ConversationMapper conversationMapper;
    private final ConversationMemberMapper conversationMemberMapper;
    private final UserMapper userMapper;
    private final GroupService groupService;

    private static final String TYPE_GROUP = Conversation.TYPE_GROUP;

    @Override
    @Transactional
    public OpenGroupResponse createGroup(String name, Long ownerId, List<Long> memberIds) {
        // 复用 GroupService 的管理员方法
        GroupResponse response = groupService.adminCreateGroup(name, ownerId, memberIds);

        // 获取群主信息
        User owner = userMapper.selectById(ownerId);

        log.info("开放API创建群组: conversationId={}, name={}, ownerId={}",
                response.getConversationId(), name, ownerId);

        return OpenGroupResponse.builder()
                .id(response.getConversationId())
                .conversationId(response.getConversationId())
                .name(name)
                .ownerId(ownerId)
                .ownerName(owner != null ? owner.getNickname() : null)
                .memberCount(response.getMemberCount())
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Override
    public OpenGroupResponse getGroupById(Long groupId) {
        Conversation conversation = conversationMapper.selectById(groupId);
        if (conversation == null || !TYPE_GROUP.equals(conversation.getType())) {
            throw new BusinessException(ResultCode.GROUP_NOT_FOUND);
        }
        return toOpenGroupResponse(conversation);
    }

    @Override
    public List<OpenGroupResponse> searchGroups(String keyword, int page, int size) {
        LambdaQueryWrapper<Conversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Conversation::getType, TYPE_GROUP);

        if (StringUtils.hasText(keyword)) {
            wrapper.like(Conversation::getName, "%" + keyword + "%");
        }

        wrapper.orderByDesc(Conversation::getCreatedAt);

        Page<Conversation> pageObj = new Page<>(page, size);
        IPage<Conversation> result = conversationMapper.selectPage(pageObj, wrapper);

        return result.getRecords().stream()
                .map(this::toOpenGroupResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<GroupMemberResponse> getGroupMembers(Long groupId) {
        // 先检查群组是否存在
        Conversation conversation = conversationMapper.selectById(groupId);
        if (conversation == null || !TYPE_GROUP.equals(conversation.getType())) {
            throw new BusinessException(ResultCode.GROUP_NOT_FOUND);
        }
        // 复用 GroupService 的无权限检查方法
        return groupService.getGroupMembersNoPermissionCheck(groupId);
    }

    @Override
    @Transactional
    public void dissolveGroup(Long groupId, String reason) {
        // 复用 GroupService 的管理员方法
        groupService.adminDissolveGroup(groupId, reason);
        log.info("开放API解散群组: groupId={}, reason={}", groupId, reason);
    }

    @Override
    @Transactional
    public void transferOwner(Long groupId, Long newOwnerId) {
        // 复用 GroupService 的管理员方法
        groupService.adminTransferOwner(groupId, newOwnerId);
        log.info("开放API转让群主: groupId={}, newOwnerId={}", groupId, newOwnerId);
    }

    @Override
    @Transactional
    public void addMember(Long groupId, Long userId) {
        // 复用 GroupService 的管理员方法
        groupService.adminAddMember(groupId, userId);
        log.info("开放API添加群成员: groupId={}, userId={}", groupId, userId);
    }

    @Override
    @Transactional
    public void addMembers(Long groupId, List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return;
        }
        for (Long userId : userIds) {
            groupService.adminAddMember(groupId, userId);
        }
        log.info("开放API批量添加群成员: groupId={}, userIds={}", groupId, userIds);
    }

    @Override
    @Transactional
    public void removeMember(Long groupId, Long memberId) {
        // 复用 GroupService 的管理员方法
        groupService.adminRemoveMember(groupId, memberId);
        log.info("开放API移除群成员: groupId={}, memberId={}", groupId, memberId);
    }

    /**
     * 转换为开放 API 响应
     */
    private OpenGroupResponse toOpenGroupResponse(Conversation conversation) {
        // 获取群主信息
        User owner = userMapper.selectById(conversation.getOwnerId());

        // 获取成员数量
        LambdaQueryWrapper<ConversationMember> memberWrapper = new LambdaQueryWrapper<>();
        memberWrapper.eq(ConversationMember::getConversationId, conversation.getId());
        long memberCount = conversationMemberMapper.selectCount(memberWrapper);

        return OpenGroupResponse.builder()
                .id(conversation.getId())
                .conversationId(conversation.getId())
                .name(conversation.getName())
                .avatar(conversation.getAvatar())
                .ownerId(conversation.getOwnerId())
                .ownerName(owner != null ? owner.getNickname() : null)
                .memberCount((int) memberCount)
                .createdAt(conversation.getCreatedAt())
                .build();
    }
}

package com.im.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.im.admin.dto.request.GroupQueryRequest;
import com.im.admin.dto.response.AdminGroupResponse;
import com.im.admin.dto.response.PageResponse;
import com.im.admin.service.AdminGroupService;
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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 管理后台群组服务实现
 * 复用 GroupService 的核心逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminGroupServiceImpl implements AdminGroupService {

    private final ConversationMapper conversationMapper;
    private final ConversationMemberMapper conversationMemberMapper;
    private final UserMapper userMapper;
    private final GroupService groupService;

    private static final String TYPE_GROUP = Conversation.TYPE_GROUP;

    @Override
    public PageResponse<AdminGroupResponse> queryGroups(GroupQueryRequest request) {
        LambdaQueryWrapper<Conversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Conversation::getType, TYPE_GROUP);

        // 关键词搜索（群名称）
        if (StringUtils.hasText(request.getKeyword())) {
            wrapper.like(Conversation::getName, "%" + request.getKeyword() + "%");
        }

        // 群主过滤
        if (request.getOwnerId() != null) {
            wrapper.eq(Conversation::getOwnerId, request.getOwnerId());
        }

        // 创建时间范围
        if (request.getStartDate() != null) {
            wrapper.ge(Conversation::getCreatedAt, request.getStartDate().atStartOfDay());
        }
        if (request.getEndDate() != null) {
            wrapper.le(Conversation::getCreatedAt, request.getEndDate().atTime(LocalTime.MAX));
        }

        // 排序
        wrapper.orderByDesc(Conversation::getCreatedAt);

        // 分页查询
        Page<Conversation> page = new Page<>(request.getPage(), request.getSize());
        IPage<Conversation> result = conversationMapper.selectPage(page, wrapper);

        List<AdminGroupResponse> list = result.getRecords().stream()
                .map(this::toAdminGroupResponse)
                .collect(Collectors.toList());

        return PageResponse.of(list, result.getTotal(), request.getPage(), request.getSize());
    }

    @Override
    public AdminGroupResponse getGroupDetail(Long groupId) {
        Conversation conversation = conversationMapper.selectById(groupId);
        if (conversation == null || !TYPE_GROUP.equals(conversation.getType())) {
            throw new BusinessException(ResultCode.GROUP_NOT_FOUND);
        }
        return toAdminGroupResponse(conversation);
    }

    @Override
    public List<GroupMemberResponse> getGroupMembers(Long groupId) {
        // 复用 GroupService 的无权限检查方法
        return groupService.getGroupMembersNoPermissionCheck(groupId);
    }

    @Override
    @Transactional
    public void dissolveGroup(Long groupId, String reason) {
        // 复用 GroupService 的管理员方法
        groupService.adminDissolveGroup(groupId, reason);
    }

    @Override
    @Transactional
    public void transferOwner(Long groupId, Long newOwnerId) {
        // 复用 GroupService 的管理员方法
        groupService.adminTransferOwner(groupId, newOwnerId);
    }

    @Override
    @Transactional
    public void removeMember(Long groupId, Long memberId) {
        // 复用 GroupService 的管理员方法
        groupService.adminRemoveMember(groupId, memberId);
    }

    @Override
    @Transactional
    public void addMember(Long groupId, Long userId) {
        // 复用 GroupService 的管理员方法
        groupService.adminAddMember(groupId, userId);
    }

    @Override
    @Transactional
    public AdminGroupResponse createGroup(String name, Long ownerId, List<Long> memberIds) {
        // 复用 GroupService 的管理员方法
        GroupResponse response = groupService.adminCreateGroup(name, ownerId, memberIds);

        // 转换为 AdminGroupResponse
        User owner = userMapper.selectById(ownerId);
        return AdminGroupResponse.builder()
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
    public long countGroups() {
        LambdaQueryWrapper<Conversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Conversation::getType, TYPE_GROUP);
        return conversationMapper.selectCount(wrapper);
    }

    @Override
    public long countTodayNewGroups() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LambdaQueryWrapper<Conversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Conversation::getType, TYPE_GROUP)
               .ge(Conversation::getCreatedAt, todayStart);
        return conversationMapper.selectCount(wrapper);
    }

    /**
     * 转换为管理响应
     */
    private AdminGroupResponse toAdminGroupResponse(Conversation conversation) {
        // 获取群主信息
        User owner = userMapper.selectById(conversation.getOwnerId());

        // 获取成员数量
        LambdaQueryWrapper<ConversationMember> memberWrapper = new LambdaQueryWrapper<>();
        memberWrapper.eq(ConversationMember::getConversationId, conversation.getId());
        long memberCount = conversationMemberMapper.selectCount(memberWrapper);

        return AdminGroupResponse.builder()
                .id(conversation.getId())
                .name(conversation.getName())
                .avatar(conversation.getAvatar())
                .ownerId(conversation.getOwnerId())
                .ownerName(owner != null ? owner.getNickname() : null)
                .memberCount((int) memberCount)
                .createdAt(conversation.getCreatedAt())
                .build();
    }
}

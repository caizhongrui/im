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
import com.im.core.entity.Conversation;
import com.im.core.entity.ConversationMember;
import com.im.core.entity.Group;
import com.im.core.entity.User;
import com.im.core.mapper.ConversationMapper;
import com.im.core.mapper.ConversationMemberMapper;
import com.im.core.mapper.GroupMapper;
import com.im.core.mapper.UserMapper;
import com.im.core.service.MessagePushService;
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
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminGroupServiceImpl implements AdminGroupService {

    private final ConversationMapper conversationMapper;
    private final ConversationMemberMapper conversationMemberMapper;
    private final GroupMapper groupMapper;
    private final UserMapper userMapper;
    private final MessagePushService messagePushService;

    private static final String TYPE_GROUP = Conversation.TYPE_GROUP; // 群聊类型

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

        // 成员数量范围
        // 注意：这里需要关联查询或者在会话表中冗余成员数量字段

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
        Conversation conversation = conversationMapper.selectById(groupId);
        if (conversation == null || !TYPE_GROUP.equals(conversation.getType())) {
            throw new BusinessException(ResultCode.GROUP_NOT_FOUND);
        }

        LambdaQueryWrapper<ConversationMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ConversationMember::getConversationId, groupId);
        List<ConversationMember> members = conversationMemberMapper.selectList(wrapper);

        return members.stream()
                .map(member -> {
                    User user = userMapper.selectById(member.getUserId());
                    return GroupMemberResponse.builder()
                            .userId(member.getUserId())
                            .nickname(user != null ? user.getNickname() : null)
                            .groupNickname(member.getNickname())
                            .avatar(user != null ? user.getAvatar() : null)
                            .role(member.getRole())
                            .joinTime(member.getJoinTime())
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void dissolveGroup(Long groupId, String reason) {
        Conversation conversation = conversationMapper.selectById(groupId);
        if (conversation == null || !TYPE_GROUP.equals(conversation.getType())) {
            throw new BusinessException(ResultCode.GROUP_NOT_FOUND);
        }

        // 删除群成员
        LambdaQueryWrapper<ConversationMember> memberWrapper = new LambdaQueryWrapper<>();
        memberWrapper.eq(ConversationMember::getConversationId, groupId);
        conversationMemberMapper.delete(memberWrapper);

        // 删除群
        conversationMapper.deleteById(groupId);

        log.info("解散群组: groupId={}, reason={}", groupId, reason);
    }

    @Override
    @Transactional
    public void transferOwner(Long groupId, Long newOwnerId) {
        Conversation conversation = conversationMapper.selectById(groupId);
        if (conversation == null || !TYPE_GROUP.equals(conversation.getType())) {
            throw new BusinessException(ResultCode.GROUP_NOT_FOUND);
        }

        // 检查新群主是否是群成员
        LambdaQueryWrapper<ConversationMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ConversationMember::getConversationId, groupId)
               .eq(ConversationMember::getUserId, newOwnerId);
        ConversationMember newOwnerMember = conversationMemberMapper.selectOne(wrapper);
        if (newOwnerMember == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "新群主不是群成员");
        }

        Long oldOwnerId = conversation.getOwnerId();

        // 更新会话群主
        conversation.setOwnerId(newOwnerId);
        conversationMapper.updateById(conversation);

        // 更新原群主角色为普通成员
        LambdaQueryWrapper<ConversationMember> oldOwnerWrapper = new LambdaQueryWrapper<>();
        oldOwnerWrapper.eq(ConversationMember::getConversationId, groupId)
                       .eq(ConversationMember::getUserId, oldOwnerId);
        ConversationMember oldOwnerMember = conversationMemberMapper.selectOne(oldOwnerWrapper);
        if (oldOwnerMember != null) {
            oldOwnerMember.setRole(ConversationMember.ROLE_MEMBER);
            conversationMemberMapper.updateById(oldOwnerMember);
        }

        // 更新新群主角色
        newOwnerMember.setRole(ConversationMember.ROLE_OWNER);
        conversationMemberMapper.updateById(newOwnerMember);

        log.info("转让群主: groupId={}, oldOwnerId={}, newOwnerId={}", groupId, oldOwnerId, newOwnerId);
    }

    @Override
    @Transactional
    public void removeMember(Long groupId, Long memberId) {
        Conversation conversation = conversationMapper.selectById(groupId);
        if (conversation == null || !TYPE_GROUP.equals(conversation.getType())) {
            throw new BusinessException(ResultCode.GROUP_NOT_FOUND);
        }

        // 不能移除群主
        if (conversation.getOwnerId().equals(memberId)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "不能移除群主");
        }

        LambdaQueryWrapper<ConversationMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ConversationMember::getConversationId, groupId)
               .eq(ConversationMember::getUserId, memberId);
        conversationMemberMapper.delete(wrapper);

        log.info("移除群成员: groupId={}, memberId={}", groupId, memberId);
    }

    @Override
    @Transactional
    public void addMember(Long groupId, Long userId) {
        Conversation conversation = conversationMapper.selectById(groupId);
        if (conversation == null || !TYPE_GROUP.equals(conversation.getType())) {
            throw new BusinessException(ResultCode.GROUP_NOT_FOUND);
        }

        // 检查用户是否存在
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        // 检查是否已经是群成员
        LambdaQueryWrapper<ConversationMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ConversationMember::getConversationId, groupId)
               .eq(ConversationMember::getUserId, userId);
        if (conversationMemberMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "用户已是群成员");
        }

        // 添加成员
        ConversationMember member = new ConversationMember();
        member.setConversationId(groupId);
        member.setUserId(userId);
        member.setRole(ConversationMember.ROLE_MEMBER);
        member.setJoinTime(LocalDateTime.now());
        conversationMemberMapper.insert(member);

        log.info("添加群成员: groupId={}, userId={}", groupId, userId);

        // 推送群组加入事件给新成员
        java.util.Map<String, Object> eventData = new java.util.HashMap<>();
        eventData.put("conversationId", groupId);
        eventData.put("name", conversation.getName());
        eventData.put("avatar", conversation.getAvatar());
        eventData.put("ownerId", conversation.getOwnerId());

        messagePushService.pushGroupEvent("MEMBER_ADDED", groupId, eventData, List.of(userId));
    }

    @Override
    @Transactional
    public AdminGroupResponse createGroup(String name, Long ownerId, List<Long> memberIds) {
        // 检查群主是否存在
        User owner = userMapper.selectById(ownerId);
        if (owner == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND, "群主用户不存在");
        }

        LocalDateTime now = LocalDateTime.now();

        // 创建会话
        Conversation conversation = new Conversation();
        conversation.setType(TYPE_GROUP);
        conversation.setName(name);
        conversation.setOwnerId(ownerId);
        conversation.setCreatedAt(now);
        conversation.setUpdatedAt(now);
        conversationMapper.insert(conversation);

        // 创建群组
        Group group = new Group();
        group.setName(name);
        group.setOwnerId(ownerId);
        group.setType(Group.TYPE_NORMAL);
        group.setMaxMembers(500);
        group.setConversationId(conversation.getId());
        group.setCreatedAt(now);
        group.setUpdatedAt(now);
        groupMapper.insert(group);

        // 添加群主为成员
        ConversationMember ownerMember = new ConversationMember();
        ownerMember.setConversationId(conversation.getId());
        ownerMember.setUserId(ownerId);
        ownerMember.setRole(ConversationMember.ROLE_OWNER);
        ownerMember.setJoinTime(now);
        conversationMemberMapper.insert(ownerMember);

        // 添加其他成员
        if (memberIds != null && !memberIds.isEmpty()) {
            for (Long memberId : memberIds) {
                if (!memberId.equals(ownerId)) {
                    User memberUser = userMapper.selectById(memberId);
                    if (memberUser != null) {
                        ConversationMember member = new ConversationMember();
                        member.setConversationId(conversation.getId());
                        member.setUserId(memberId);
                        member.setRole(ConversationMember.ROLE_MEMBER);
                        member.setJoinTime(now);
                        conversationMemberMapper.insert(member);
                    }
                }
            }
        }

        log.info("创建群组: groupId={}, name={}, ownerId={}", group.getId(), name, ownerId);

        // 推送群组创建事件给所有成员
        List<Long> allMemberIds = new java.util.ArrayList<>();
        allMemberIds.add(ownerId);
        if (memberIds != null) {
            allMemberIds.addAll(memberIds);
        }

        java.util.Map<String, Object> eventData = new java.util.HashMap<>();
        eventData.put("conversationId", conversation.getId());
        eventData.put("name", name);
        eventData.put("avatar", conversation.getAvatar());
        eventData.put("ownerId", ownerId);
        eventData.put("ownerName", owner.getNickname());
        eventData.put("memberCount", allMemberIds.size());
        eventData.put("createdAt", now.toString());

        messagePushService.pushGroupEvent("GROUP_CREATED", conversation.getId(), eventData, allMemberIds);

        return AdminGroupResponse.builder()
                .id(conversation.getId())
                .conversationId(conversation.getId())
                .name(name)
                .ownerId(ownerId)
                .ownerName(owner.getNickname())
                .memberCount(memberIds != null ? memberIds.size() + 1 : 1)
                .createdAt(now)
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

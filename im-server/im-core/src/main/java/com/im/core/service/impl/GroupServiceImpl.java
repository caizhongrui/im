package com.im.core.service.impl;

import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.core.dto.request.CreateAnnouncementRequest;
import com.im.core.dto.request.CreateGroupRequest;
import com.im.core.dto.request.UpdateGroupRequest;
import com.im.core.dto.response.GroupAnnouncementResponse;
import com.im.core.dto.response.GroupMemberResponse;
import com.im.core.dto.response.GroupResponse;
import com.im.core.entity.Conversation;
import com.im.core.entity.ConversationMember;
import com.im.core.entity.Group;
import com.im.core.entity.GroupAnnouncement;
import com.im.core.entity.User;
import com.im.core.mapper.ConversationMapper;
import com.im.core.mapper.ConversationMemberMapper;
import com.im.core.mapper.GroupAnnouncementMapper;
import com.im.core.mapper.GroupMapper;
import com.im.core.mapper.UserMapper;
import com.im.core.service.GroupService;
import com.im.core.service.MessagePushService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 群组服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GroupServiceImpl implements GroupService {

    private final GroupMapper groupMapper;
    private final GroupAnnouncementMapper announcementMapper;
    private final ConversationMapper conversationMapper;
    private final ConversationMemberMapper memberMapper;
    private final UserMapper userMapper;
    private final MessagePushService messagePushService;

    private static final int DEFAULT_MAX_MEMBERS = 500;

    @Override
    @Transactional
    public GroupResponse createGroup(Long userId, CreateGroupRequest request) {
        return doCreateGroup(request.getName(), request.getAvatar(), request.getDescription(),
                userId, request.getMemberIds(), request.getMaxMembers());
    }

    @Override
    @Transactional
    public GroupResponse adminCreateGroup(String name, Long ownerId, List<Long> memberIds) {
        GroupResponse response = doCreateGroup(name, null, null, ownerId, memberIds, null);

        // 推送群组创建事件给所有成员
        List<Long> allMemberIds = new ArrayList<>();
        allMemberIds.add(ownerId);
        if (memberIds != null) {
            allMemberIds.addAll(memberIds);
        }

        User owner = userMapper.selectById(ownerId);
        Map<String, Object> eventData = new HashMap<>();
        eventData.put("conversationId", response.getConversationId());
        eventData.put("name", name);
        eventData.put("avatar", response.getAvatar());
        eventData.put("ownerId", ownerId);
        eventData.put("ownerName", owner != null ? owner.getNickname() : null);
        eventData.put("memberCount", allMemberIds.size());
        eventData.put("createdAt", LocalDateTime.now().toString());

        messagePushService.pushGroupEvent("GROUP_CREATED", response.getConversationId(), eventData, allMemberIds);

        return response;
    }

    /**
     * 创建群组核心逻辑
     */
    private GroupResponse doCreateGroup(String name, String avatar, String description,
                                         Long ownerId, List<Long> memberIds, Integer maxMembers) {
        // 创建会话
        Conversation conversation = new Conversation();
        conversation.setType(Conversation.TYPE_GROUP);
        conversation.setName(name);
        conversation.setAvatar(avatar);
        conversation.setOwnerId(ownerId);
        conversation.setCreatedAt(LocalDateTime.now());
        conversation.setUpdatedAt(LocalDateTime.now());
        conversationMapper.insert(conversation);

        // 创建群组
        Group group = new Group();
        group.setName(name);
        group.setAvatar(avatar);
        group.setDescription(description);
        group.setOwnerId(ownerId);
        group.setType(Group.TYPE_NORMAL);
        group.setMaxMembers(maxMembers != null ? maxMembers : DEFAULT_MAX_MEMBERS);
        group.setConversationId(conversation.getId());
        group.setCreatedAt(LocalDateTime.now());
        group.setUpdatedAt(LocalDateTime.now());
        groupMapper.insert(group);

        // 添加创建者为群主
        addMember(conversation.getId(), ownerId, ConversationMember.ROLE_OWNER);

        // 添加其他成员
        if (memberIds != null) {
            for (Long memberId : memberIds) {
                if (!memberId.equals(ownerId)) {
                    addMember(conversation.getId(), memberId, ConversationMember.ROLE_MEMBER);
                }
            }
        }

        log.info("群组创建成功: groupId={}, name={}, ownerId={}", group.getId(), group.getName(), ownerId);

        return buildGroupResponse(group, 1 + (memberIds != null ? memberIds.size() : 0));
    }

    @Override
    public GroupResponse getGroup(Long userId, Long groupId) {
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        // 检查用户是否是群成员
        ConversationMember member = memberMapper.findByConversationAndUser(group.getConversationId(), userId);
        if (member == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该群组的成员");
        }

        int memberCount = memberMapper.findMemberIdsByConversation(group.getConversationId()).size();
        return buildGroupResponse(group, memberCount);
    }

    @Override
    public List<GroupResponse> getUserGroups(Long userId) {
        List<Group> groups = groupMapper.findUserGroups(userId);

        return groups.stream()
                .map(group -> {
                    int memberCount = memberMapper.findMemberIdsByConversation(group.getConversationId()).size();
                    return buildGroupResponse(group, memberCount);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public GroupResponse updateGroup(Long userId, Long groupId, UpdateGroupRequest request) {
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        // 检查权限（只有群主和管理员可以修改群信息）
        if (!isOwnerOrAdmin(userId, groupId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有群主或管理员可以修改群信息");
        }

        // 更新群组信息
        if (request.getName() != null) {
            group.setName(request.getName());
        }
        if (request.getAvatar() != null) {
            group.setAvatar(request.getAvatar());
        }
        if (request.getDescription() != null) {
            group.setDescription(request.getDescription());
        }
        group.setUpdatedAt(LocalDateTime.now());
        groupMapper.updateById(group);

        // 同步更新会话信息
        Conversation conversation = conversationMapper.selectById(group.getConversationId());
        if (conversation != null) {
            conversation.setName(group.getName());
            conversation.setAvatar(group.getAvatar());
            conversation.setUpdatedAt(LocalDateTime.now());
            conversationMapper.updateById(conversation);
        }

        int memberCount = memberMapper.findMemberIdsByConversation(group.getConversationId()).size();
        GroupResponse response = buildGroupResponse(group, memberCount);

        // 推送群组更新事件给所有成员
        List<Long> allMemberIds = memberMapper.findMemberIdsByConversation(group.getConversationId());
        Map<String, Object> eventData = new HashMap<>();
        eventData.put("group", response);
        eventData.put("operatorId", userId);
        messagePushService.pushGroupEvent("GROUP_UPDATED", group.getConversationId(), eventData, allMemberIds);

        log.info("群组信息更新成功: groupId={}, userId={}", groupId, userId);
        return response;
    }

    @Override
    @Transactional
    public void dissolveGroup(Long userId, Long groupId) {
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        // 群主或管理员可以解散群组
        if (!isOwnerOrAdmin(userId, groupId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有群主或管理员可以解散群组");
        }

        doDissolveGroup(group, userId);
    }

    @Override
    @Transactional
    public void adminDissolveGroup(Long conversationId, String reason) {
        Group group = groupMapper.findByConversationId(conversationId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        doDissolveGroup(group, null);
        log.info("管理员解散群组: conversationId={}, reason={}", conversationId, reason);
    }

    /**
     * 解散群组核心逻辑
     */
    private void doDissolveGroup(Group group, Long operatorId) {
        // 软删除群组
        group.setDeleted(true);
        group.setUpdatedAt(LocalDateTime.now());
        groupMapper.updateById(group);

        // 获取所有成员ID（在删除前获取）
        List<Long> allMemberIds = memberMapper.findMemberIdsByConversation(group.getConversationId());
        Long conversationId = group.getConversationId();
        String groupName = group.getName();

        // 软删除会话
        Conversation conversation = conversationMapper.selectById(group.getConversationId());
        if (conversation != null) {
            conversation.setDeleted(true);
            conversation.setUpdatedAt(LocalDateTime.now());
            conversationMapper.updateById(conversation);
        }

        // 推送群组解散事件
        Map<String, Object> eventData = new HashMap<>();
        eventData.put("groupName", groupName);
        eventData.put("operatorId", operatorId);
        messagePushService.pushGroupEvent("GROUP_DISSOLVED", conversationId, eventData, allMemberIds);

        log.info("群组解散成功: groupId={}", group.getId());
    }

    @Override
    @Transactional
    public void addMembers(Long userId, Long groupId, List<Long> memberIds) {
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        // 检查操作者是否是群成员（任何群成员都可以邀请他人进群）
        ConversationMember currentMember = memberMapper.findByConversationAndUser(group.getConversationId(), userId);
        if (currentMember == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该群组的成员");
        }

        doAddMembers(group, memberIds, userId);
    }

    @Override
    @Transactional
    public void adminAddMember(Long conversationId, Long userId) {
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null || !Conversation.TYPE_GROUP.equals(conversation.getType())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        // 检查用户是否存在
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }

        Group group = groupMapper.findByConversationId(conversationId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        doAddMembers(group, List.of(userId), null);
    }

    /**
     * 添加成员核心逻辑
     */
    private void doAddMembers(Group group, List<Long> memberIds, Long operatorId) {
        // 检查人数限制
        List<Long> existingMemberIds = memberMapper.findMemberIdsByConversation(group.getConversationId());
        if (existingMemberIds.size() + memberIds.size() > group.getMaxMembers()) {
            throw new BusinessException(ResultCode.OPERATION_NOT_ALLOWED, "超出群组最大人数限制");
        }

        // 添加成员
        List<Long> addedMemberIds = new ArrayList<>();
        for (Long memberId : memberIds) {
            if (!existingMemberIds.contains(memberId)) {
                addMember(group.getConversationId(), memberId, ConversationMember.ROLE_MEMBER);
                addedMemberIds.add(memberId);
            }
        }

        // 获取新增成员的用户信息
        List<Map<String, Object>> addedMembers = new ArrayList<>();
        if (!addedMemberIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(addedMemberIds);
            for (User user : users) {
                Map<String, Object> memberInfo = new HashMap<>();
                memberInfo.put("userId", user.getId());
                memberInfo.put("nickname", user.getNickname());
                memberInfo.put("avatar", user.getAvatar());
                addedMembers.add(memberInfo);
            }
        }

        // 推送成员加入事件给所有群成员（包括新加入的）
        List<Long> allMemberIds = memberMapper.findMemberIdsByConversation(group.getConversationId());
        Map<String, Object> eventData = new HashMap<>();
        eventData.put("addedMembers", addedMembers);
        eventData.put("operatorId", operatorId);

        // 获取会话信息用于推送
        Conversation conversation = conversationMapper.selectById(group.getConversationId());
        eventData.put("conversationId", group.getConversationId());
        eventData.put("name", conversation != null ? conversation.getName() : group.getName());
        eventData.put("avatar", conversation != null ? conversation.getAvatar() : group.getAvatar());
        eventData.put("ownerId", group.getOwnerId());

        messagePushService.pushGroupEvent("GROUP_MEMBER_ADDED", group.getConversationId(), eventData, allMemberIds);

        log.info("添加群成员成功: groupId={}, memberIds={}", group.getId(), memberIds);
    }

    @Override
    @Transactional
    public void removeMember(Long userId, Long groupId, Long memberId) {
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        // 不能移除群主
        if (group.getOwnerId().equals(memberId)) {
            throw new BusinessException(ResultCode.OPERATION_NOT_ALLOWED, "不能移除群主");
        }

        // 检查权限
        if (!isOwnerOrAdmin(userId, groupId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有群主或管理员可以移除成员");
        }

        // 管理员不能移除其他管理员（只有群主可以）
        ConversationMember memberToRemove = memberMapper.findByConversationAndUser(group.getConversationId(), memberId);
        if (memberToRemove == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "该用户不是群成员");
        }

        if (ConversationMember.ROLE_ADMIN.equals(memberToRemove.getRole()) && !group.getOwnerId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有群主可以移除管理员");
        }

        doRemoveMember(group, memberId, userId);
    }

    @Override
    @Transactional
    public void adminRemoveMember(Long conversationId, Long memberId) {
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null || !Conversation.TYPE_GROUP.equals(conversation.getType())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        // 不能移除群主
        if (conversation.getOwnerId().equals(memberId)) {
            throw new BusinessException(ResultCode.OPERATION_NOT_ALLOWED, "不能移除群主");
        }

        Group group = groupMapper.findByConversationId(conversationId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        doRemoveMember(group, memberId, null);
    }

    /**
     * 移除成员核心逻辑
     */
    private void doRemoveMember(Group group, Long memberId, Long operatorId) {
        ConversationMember memberToRemove = memberMapper.findByConversationAndUser(group.getConversationId(), memberId);
        if (memberToRemove == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "该用户不是群成员");
        }

        // 获取被移除成员的信息
        User removedUser = userMapper.selectById(memberId);

        // 逻辑删除成员（使用 deleteById 触发 @TableLogic）
        memberMapper.deleteById(memberToRemove.getId());

        // 推送成员被移除事件给所有群成员（包括被移除的成员）
        List<Long> allMemberIds = memberMapper.findMemberIdsByConversation(group.getConversationId());
        allMemberIds.add(memberId);  // 确保被移除的成员也收到通知
        Map<String, Object> eventData = new HashMap<>();
        eventData.put("removedUserId", memberId);
        eventData.put("removedUserName", removedUser != null ? removedUser.getNickname() : "");
        eventData.put("operatorId", operatorId);
        messagePushService.pushGroupEvent("GROUP_MEMBER_REMOVED", group.getConversationId(), eventData, allMemberIds);

        log.info("移除群成员成功: groupId={}, memberId={}", group.getId(), memberId);
    }

    @Override
    @Transactional
    public void leaveGroup(Long userId, Long groupId) {
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        // 群主不能直接退出，必须先转让群主
        if (group.getOwnerId().equals(userId)) {
            throw new BusinessException(ResultCode.OPERATION_NOT_ALLOWED, "群主退出前需要先转让群主");
        }

        ConversationMember member = memberMapper.findByConversationAndUser(group.getConversationId(), userId);
        if (member == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "您不是该群组的成员");
        }

        // 获取退出成员的信息
        User leavingUser = userMapper.selectById(userId);

        // 逻辑删除成员（使用 deleteById 触发 @TableLogic）
        memberMapper.deleteById(member.getId());

        // 推送成员退出事件给所有群成员（包括退出的成员自己）
        List<Long> allMemberIds = memberMapper.findMemberIdsByConversation(group.getConversationId());
        allMemberIds.add(userId);  // 确保退出的成员也收到通知
        Map<String, Object> eventData = new HashMap<>();
        eventData.put("leftUserId", userId);
        eventData.put("leftUserName", leavingUser != null ? leavingUser.getNickname() : "");
        messagePushService.pushGroupEvent("GROUP_MEMBER_LEFT", group.getConversationId(), eventData, allMemberIds);

        log.info("退出群组成功: groupId={}, userId={}", groupId, userId);
    }

    @Override
    public List<GroupMemberResponse> getGroupMembers(Long userId, Long groupId) {
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        // 检查用户是否是群成员
        ConversationMember currentMember = memberMapper.findByConversationAndUser(group.getConversationId(), userId);
        if (currentMember == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该群组的成员");
        }

        return doGetGroupMembers(group.getConversationId());
    }

    @Override
    public List<GroupMemberResponse> getGroupMembersNoPermissionCheck(Long conversationId) {
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null || !Conversation.TYPE_GROUP.equals(conversation.getType())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }
        return doGetGroupMembers(conversationId);
    }

    /**
     * 获取群成员核心逻辑
     */
    private List<GroupMemberResponse> doGetGroupMembers(Long conversationId) {
        List<Long> memberIds = memberMapper.findMemberIdsByConversation(conversationId);
        if (memberIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 批量获取用户信息
        List<User> users = userMapper.selectBatchIds(memberIds);
        Map<Long, User> userMap = users.stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        // 获取成员信息
        List<GroupMemberResponse> result = new ArrayList<>();
        for (Long memberId : memberIds) {
            ConversationMember member = memberMapper.findByConversationAndUser(conversationId, memberId);
            User user = userMap.get(memberId);
            if (member != null && user != null) {
                result.add(GroupMemberResponse.fromEntity(member, user));
            }
        }

        // 按角色排序：群主 > 管理员 > 普通成员
        result.sort((a, b) -> {
            int roleA = getRoleWeight(a.getRole());
            int roleB = getRoleWeight(b.getRole());
            return roleB - roleA;
        });

        return result;
    }

    @Override
    @Transactional
    public void transferOwner(Long userId, Long groupId, Long newOwnerId) {
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        // 只有群主可以转让
        if (!group.getOwnerId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有群主可以转让群主");
        }

        doTransferOwner(group, newOwnerId);
    }

    @Override
    @Transactional
    public void adminTransferOwner(Long conversationId, Long newOwnerId) {
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null || !Conversation.TYPE_GROUP.equals(conversation.getType())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        Group group = groupMapper.findByConversationId(conversationId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        doTransferOwner(group, newOwnerId);
    }

    /**
     * 转让群主核心逻辑
     */
    private void doTransferOwner(Group group, Long newOwnerId) {
        Long oldOwnerId = group.getOwnerId();

        // 检查新群主是否是群成员
        ConversationMember newOwnerMember = memberMapper.findByConversationAndUser(group.getConversationId(), newOwnerId);
        if (newOwnerMember == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "目标用户不是群成员");
        }

        // 更新原群主为普通成员
        ConversationMember oldOwnerMember = memberMapper.findByConversationAndUser(group.getConversationId(), oldOwnerId);
        if (oldOwnerMember != null) {
            oldOwnerMember.setRole(ConversationMember.ROLE_MEMBER);
            oldOwnerMember.setUpdatedAt(LocalDateTime.now());
            memberMapper.updateById(oldOwnerMember);
        }

        // 更新新群主
        newOwnerMember.setRole(ConversationMember.ROLE_OWNER);
        newOwnerMember.setUpdatedAt(LocalDateTime.now());
        memberMapper.updateById(newOwnerMember);

        // 更新群组和会话的群主ID
        group.setOwnerId(newOwnerId);
        group.setUpdatedAt(LocalDateTime.now());
        groupMapper.updateById(group);

        Conversation conversation = conversationMapper.selectById(group.getConversationId());
        if (conversation != null) {
            conversation.setOwnerId(newOwnerId);
            conversation.setUpdatedAt(LocalDateTime.now());
            conversationMapper.updateById(conversation);
        }

        log.info("群主转让成功: groupId={}, oldOwner={}, newOwner={}", group.getId(), oldOwnerId, newOwnerId);
    }

    @Override
    @Transactional
    public void setAdmin(Long userId, Long groupId, Long memberId, boolean isAdmin) {
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        // 只有群主可以设置管理员
        if (!group.getOwnerId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有群主可以设置管理员");
        }

        // 不能设置群主
        if (group.getOwnerId().equals(memberId)) {
            throw new BusinessException(ResultCode.OPERATION_NOT_ALLOWED, "不能修改群主角色");
        }

        ConversationMember member = memberMapper.findByConversationAndUser(group.getConversationId(), memberId);
        if (member == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "目标用户不是群成员");
        }

        member.setRole(isAdmin ? ConversationMember.ROLE_ADMIN : ConversationMember.ROLE_MEMBER);
        member.setUpdatedAt(LocalDateTime.now());
        memberMapper.updateById(member);

        log.info("设置管理员: groupId={}, memberId={}, isAdmin={}", groupId, memberId, isAdmin);
    }

    @Override
    @Transactional
    public void setMemberNickname(Long userId, Long groupId, String nickname) {
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        ConversationMember member = memberMapper.findByConversationAndUser(group.getConversationId(), userId);
        if (member == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该群组的成员");
        }

        member.setNickname(nickname);
        member.setUpdatedAt(LocalDateTime.now());
        memberMapper.updateById(member);
    }

    @Override
    @Transactional
    public GroupAnnouncementResponse createAnnouncement(Long userId, Long groupId, CreateAnnouncementRequest request) {
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        // 检查权限
        if (!isOwnerOrAdmin(userId, groupId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有群主或管理员可以发布公告");
        }

        GroupAnnouncement announcement = new GroupAnnouncement();
        announcement.setGroupId(groupId);
        announcement.setContent(request.getContent());
        announcement.setPublisherId(userId);
        announcement.setIsPinned(request.getIsPinned() != null && request.getIsPinned());
        announcement.setCreatedAt(LocalDateTime.now());
        announcement.setUpdatedAt(LocalDateTime.now());
        announcementMapper.insert(announcement);

        // 通知群成员
        List<Long> memberIds = memberMapper.findMemberIdsByConversation(group.getConversationId());
        messagePushService.pushSystemNotification("群公告", "群组「" + group.getName() + "」发布了新公告", memberIds);

        User publisher = userMapper.selectById(userId);
        GroupAnnouncementResponse response = GroupAnnouncementResponse.fromEntity(announcement);
        if (publisher != null) {
            response.setPublisherName(publisher.getNickname());
            response.setPublisherAvatar(publisher.getAvatar());
        }

        log.info("发布群公告成功: groupId={}, announcementId={}", groupId, announcement.getId());

        return response;
    }

    @Override
    public List<GroupAnnouncementResponse> getAnnouncements(Long userId, Long groupId) {
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        // 检查用户是否是群成员
        ConversationMember member = memberMapper.findByConversationAndUser(group.getConversationId(), userId);
        if (member == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该群组的成员");
        }

        List<GroupAnnouncement> announcements = announcementMapper.findByGroupId(groupId);

        // 获取发布者信息
        List<Long> publisherIds = announcements.stream()
                .map(GroupAnnouncement::getPublisherId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, User> publisherMap = publisherIds.isEmpty() ? Map.of() :
                userMapper.selectBatchIds(publisherIds).stream()
                        .collect(Collectors.toMap(User::getId, u -> u));

        return announcements.stream()
                .map(announcement -> {
                    GroupAnnouncementResponse response = GroupAnnouncementResponse.fromEntity(announcement);
                    User publisher = publisherMap.get(announcement.getPublisherId());
                    if (publisher != null) {
                        response.setPublisherName(publisher.getNickname());
                        response.setPublisherAvatar(publisher.getAvatar());
                    }
                    return response;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteAnnouncement(Long userId, Long groupId, Long announcementId) {
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        // 检查权限
        if (!isOwnerOrAdmin(userId, groupId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有群主或管理员可以删除公告");
        }

        GroupAnnouncement announcement = announcementMapper.selectById(announcementId);
        if (announcement == null || !announcement.getGroupId().equals(groupId)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "公告不存在");
        }

        announcement.setDeleted(true);
        announcement.setUpdatedAt(LocalDateTime.now());
        announcementMapper.updateById(announcement);

        log.info("删除群公告成功: groupId={}, announcementId={}", groupId, announcementId);
    }

    @Override
    @Transactional
    public void pinAnnouncement(Long userId, Long groupId, Long announcementId, boolean isPinned) {
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        // 检查权限
        if (!isOwnerOrAdmin(userId, groupId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有群主或管理员可以置顶公告");
        }

        GroupAnnouncement announcement = announcementMapper.selectById(announcementId);
        if (announcement == null || !announcement.getGroupId().equals(groupId)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "公告不存在");
        }

        announcement.setIsPinned(isPinned);
        announcement.setUpdatedAt(LocalDateTime.now());
        announcementMapper.updateById(announcement);
    }

    @Override
    public GroupResponse getGroupByConversationId(Long conversationId) {
        Group group = groupMapper.findByConversationId(conversationId);
        if (group == null) {
            return null;
        }
        int memberCount = memberMapper.findMemberIdsByConversation(group.getConversationId()).size();
        return buildGroupResponse(group, memberCount);
    }

    @Override
    public List<GroupMemberResponse> getGroupMembersByConversationId(Long userId, Long conversationId) {
        // 检查用户是否是会话成员
        ConversationMember currentMember = memberMapper.findByConversationAndUser(conversationId, userId);
        if (currentMember == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该群组的成员");
        }

        List<Long> memberIds = memberMapper.findMemberIdsByConversation(conversationId);
        if (memberIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 批量获取用户信息
        List<User> users = userMapper.selectBatchIds(memberIds);
        Map<Long, User> userMap = users.stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        // 获取所有成员信息
        List<ConversationMember> members = memberMapper.findMembersByConversation(conversationId);

        return members.stream()
                .map(member -> {
                    User user = userMap.get(member.getUserId());
                    return GroupMemberResponse.builder()
                            .userId(member.getUserId())
                            .nickname(user != null ? user.getNickname() : null)
                            .avatar(user != null ? user.getAvatar() : null)
                            .role(member.getRole())
                            .groupNickname(member.getNickname())
                            .joinTime(member.getJoinTime())
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Override
    public boolean isOwnerOrAdmin(Long userId, Long groupId) {
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            return false;
        }

        ConversationMember member = memberMapper.findByConversationAndUser(group.getConversationId(), userId);
        if (member == null) {
            return false;
        }

        return ConversationMember.ROLE_OWNER.equals(member.getRole())
                || ConversationMember.ROLE_ADMIN.equals(member.getRole());
    }

    /**
     * 添加会话成员
     */
    private void addMember(Long conversationId, Long userId, String role) {
        // 检查是否存在已删除的成员记录
        ConversationMember existingMember = memberMapper.findByConversationAndUserIncludeDeleted(conversationId, userId);

        if (existingMember != null) {
            // 如果存在已删除的记录，恢复它
            memberMapper.restoreMember(conversationId, userId, role, LocalDateTime.now(), LocalDateTime.now());
        } else {
            // 否则插入新记录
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

    /**
     * 构建群组响应
     */
    private GroupResponse buildGroupResponse(Group group, int memberCount) {
        GroupResponse response = GroupResponse.fromEntity(group);
        response.setMemberCount(memberCount);

        // 获取群主信息
        User owner = userMapper.selectById(group.getOwnerId());
        if (owner != null) {
            response.setOwnerName(owner.getNickname());
        }

        return response;
    }

    /**
     * 获取角色权重（用于排序）
     */
    private int getRoleWeight(String role) {
        if (ConversationMember.ROLE_OWNER.equals(role)) {
            return 3;
        } else if (ConversationMember.ROLE_ADMIN.equals(role)) {
            return 2;
        }
        return 1;
    }

    /**
     * 根据会话ID获取群组（内部方法）
     */
    private Group getGroupByConversationIdInternal(Long conversationId) {
        Group group = groupMapper.findByConversationId(conversationId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }
        return group;
    }

    @Override
    @Transactional
    public GroupResponse updateGroupByConversationId(Long userId, Long conversationId, UpdateGroupRequest request) {
        Group group = getGroupByConversationIdInternal(conversationId);
        return updateGroup(userId, group.getId(), request);
    }

    @Override
    @Transactional
    public void addMembersByConversationId(Long userId, Long conversationId, List<Long> memberIds) {
        Group group = getGroupByConversationIdInternal(conversationId);
        addMembers(userId, group.getId(), memberIds);
    }

    @Override
    @Transactional
    public void removeMemberByConversationId(Long userId, Long conversationId, Long memberId) {
        Group group = getGroupByConversationIdInternal(conversationId);
        removeMember(userId, group.getId(), memberId);
    }

    @Override
    @Transactional
    public void leaveGroupByConversationId(Long userId, Long conversationId) {
        Group group = getGroupByConversationIdInternal(conversationId);
        leaveGroup(userId, group.getId());
    }

    @Override
    @Transactional
    public void dissolveGroupByConversationId(Long userId, Long conversationId) {
        Group group = getGroupByConversationIdInternal(conversationId);
        dissolveGroup(userId, group.getId());
    }

    @Override
    public boolean isOwnerOrAdminByConversationId(Long userId, Long conversationId) {
        ConversationMember member = memberMapper.findByConversationAndUser(conversationId, userId);
        if (member == null) {
            return false;
        }
        return ConversationMember.ROLE_OWNER.equals(member.getRole())
                || ConversationMember.ROLE_ADMIN.equals(member.getRole());
    }
}

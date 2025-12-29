package com.im.core.service;

import com.im.core.dto.request.CreateAnnouncementRequest;
import com.im.core.dto.request.CreateGroupRequest;
import com.im.core.dto.request.UpdateGroupRequest;
import com.im.core.dto.response.GroupAnnouncementResponse;
import com.im.core.dto.response.GroupMemberResponse;
import com.im.core.dto.response.GroupResponse;

import java.util.List;

/**
 * 群组服务接口
 */
public interface GroupService {

    /**
     * 创建群组
     */
    GroupResponse createGroup(Long userId, CreateGroupRequest request);

    /**
     * 获取群组详情
     */
    GroupResponse getGroup(Long userId, Long groupId);

    /**
     * 获取用户加入的群组列表
     */
    List<GroupResponse> getUserGroups(Long userId);

    /**
     * 更新群组信息
     */
    GroupResponse updateGroup(Long userId, Long groupId, UpdateGroupRequest request);

    /**
     * 解散群组
     */
    void dissolveGroup(Long userId, Long groupId);

    /**
     * 添加群成员
     */
    void addMembers(Long userId, Long groupId, List<Long> memberIds);

    /**
     * 移除群成员
     */
    void removeMember(Long userId, Long groupId, Long memberId);

    /**
     * 退出群组
     */
    void leaveGroup(Long userId, Long groupId);

    /**
     * 获取群成员列表
     */
    List<GroupMemberResponse> getGroupMembers(Long userId, Long groupId);

    /**
     * 转让群主
     */
    void transferOwner(Long userId, Long groupId, Long newOwnerId);

    /**
     * 设置管理员
     */
    void setAdmin(Long userId, Long groupId, Long memberId, boolean isAdmin);

    /**
     * 设置成员群昵称
     */
    void setMemberNickname(Long userId, Long groupId, String nickname);

    /**
     * 创建群公告
     */
    GroupAnnouncementResponse createAnnouncement(Long userId, Long groupId, CreateAnnouncementRequest request);

    /**
     * 获取群公告列表
     */
    List<GroupAnnouncementResponse> getAnnouncements(Long userId, Long groupId);

    /**
     * 删除群公告
     */
    void deleteAnnouncement(Long userId, Long groupId, Long announcementId);

    /**
     * 置顶群公告
     */
    void pinAnnouncement(Long userId, Long groupId, Long announcementId, boolean isPinned);

    /**
     * 根据会话ID获取群组
     */
    GroupResponse getGroupByConversationId(Long conversationId);

    /**
     * 根据会话ID获取群成员列表
     */
    List<GroupMemberResponse> getGroupMembersByConversationId(Long userId, Long conversationId);

    /**
     * 检查用户是否是群主或管理员
     */
    boolean isOwnerOrAdmin(Long userId, Long groupId);

    // ============= 管理员专用方法（跳过权限检查） =============

    /**
     * 管理员创建群组
     */
    GroupResponse adminCreateGroup(String name, Long ownerId, List<Long> memberIds);

    /**
     * 管理员解散群组
     */
    void adminDissolveGroup(Long conversationId, String reason);

    /**
     * 管理员添加成员
     */
    void adminAddMember(Long conversationId, Long userId);

    /**
     * 管理员移除成员
     */
    void adminRemoveMember(Long conversationId, Long memberId);

    /**
     * 管理员转让群主
     */
    void adminTransferOwner(Long conversationId, Long newOwnerId);

    /**
     * 获取群成员列表（无权限检查）
     */
    List<GroupMemberResponse> getGroupMembersNoPermissionCheck(Long conversationId);

    /**
     * 根据会话ID更新群组信息
     */
    GroupResponse updateGroupByConversationId(Long userId, Long conversationId, UpdateGroupRequest request);

    /**
     * 根据会话ID添加群成员
     */
    void addMembersByConversationId(Long userId, Long conversationId, List<Long> memberIds);

    /**
     * 根据会话ID移除群成员
     */
    void removeMemberByConversationId(Long userId, Long conversationId, Long memberId);

    /**
     * 根据会话ID退出群组
     */
    void leaveGroupByConversationId(Long userId, Long conversationId);

    /**
     * 根据会话ID解散群组
     */
    void dissolveGroupByConversationId(Long userId, Long conversationId);

    /**
     * 检查用户在会话中是否是群主或管理员
     */
    boolean isOwnerOrAdminByConversationId(Long userId, Long conversationId);
}

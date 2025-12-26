package com.im.core.controller;

import com.im.common.result.Result;
import com.im.core.dto.request.CreateConversationRequest;
import com.im.core.dto.request.UpdateGroupRequest;
import com.im.core.dto.response.ConversationResponse;
import com.im.core.dto.response.GroupMemberResponse;
import com.im.core.dto.response.GroupResponse;
import com.im.core.security.UserPrincipal;
import com.im.core.service.ConversationService;
import com.im.core.service.GroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 会话控制器
 */
@RestController
@RequestMapping("/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;
    private final GroupService groupService;

    /**
     * 创建会话
     */
    @PostMapping
    public Result<ConversationResponse> createConversation(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateConversationRequest request) {
        ConversationResponse response = conversationService.createConversation(principal.getId(), request);
        return Result.success(response);
    }

    /**
     * 获取或创建私聊会话
     */
    @PostMapping("/private/{targetUserId}")
    public Result<ConversationResponse> getOrCreatePrivateConversation(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long targetUserId) {
        ConversationResponse response = conversationService.getOrCreatePrivateConversation(principal.getId(), targetUserId);
        return Result.success(response);
    }

    /**
     * 获取会话详情
     */
    @GetMapping("/{conversationId}")
    public Result<ConversationResponse> getConversation(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long conversationId) {
        ConversationResponse response = conversationService.getConversation(principal.getId(), conversationId);
        return Result.success(response);
    }

    /**
     * 获取当前用户的会话列表
     */
    @GetMapping
    public Result<List<ConversationResponse>> getUserConversations(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<ConversationResponse> conversations = conversationService.getUserConversations(principal.getId());
        return Result.success(conversations);
    }

    /**
     * 置顶会话
     */
    @PutMapping("/{conversationId}/pin")
    public Result<Void> pinConversation(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long conversationId,
            @RequestParam boolean isPinned) {
        conversationService.pinConversation(principal.getId(), conversationId, isPinned);
        return Result.success();
    }

    /**
     * 静音会话
     */
    @PutMapping("/{conversationId}/mute")
    public Result<Void> muteConversation(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long conversationId,
            @RequestParam boolean isMuted) {
        conversationService.muteConversation(principal.getId(), conversationId, isMuted);
        return Result.success();
    }

    /**
     * 标记会话已读
     */
    @PutMapping("/{conversationId}/read")
    public Result<Void> markAsRead(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long conversationId,
            @RequestParam Long lastMessageId) {
        conversationService.clearUnreadCount(principal.getId(), conversationId, lastMessageId);
        return Result.success();
    }

    /**
     * 删除会话
     */
    @DeleteMapping("/{conversationId}")
    public Result<Void> deleteConversation(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long conversationId) {
        conversationService.deleteConversation(principal.getId(), conversationId);
        return Result.success();
    }

    /**
     * 获取会话成员ID列表
     */
    @GetMapping("/{conversationId}/members")
    public Result<List<Long>> getConversationMembers(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long conversationId) {
        // 检查权限
        if (!conversationService.isMember(principal.getId(), conversationId)) {
            return Result.fail(403, "您不是该会话的成员");
        }
        List<Long> memberIds = conversationService.getConversationMemberIds(conversationId);
        return Result.success(memberIds);
    }

    /**
     * 获取群聊成员详细信息
     */
    @GetMapping("/{conversationId}/group-members")
    public Result<List<GroupMemberResponse>> getGroupMembers(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long conversationId) {
        List<GroupMemberResponse> members = groupService.getGroupMembersByConversationId(principal.getId(), conversationId);
        return Result.success(members);
    }

    /**
     * 获取群组信息
     */
    @GetMapping("/{conversationId}/group")
    public Result<GroupResponse> getGroupInfo(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long conversationId) {
        // 检查权限
        if (!conversationService.isMember(principal.getId(), conversationId)) {
            return Result.fail(403, "您不是该会话的成员");
        }
        GroupResponse group = groupService.getGroupByConversationId(conversationId);
        return Result.success(group);
    }

    /**
     * 更新群组信息
     */
    @PutMapping("/{conversationId}/group")
    public Result<GroupResponse> updateGroup(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long conversationId,
            @Valid @RequestBody UpdateGroupRequest request) {
        GroupResponse group = groupService.updateGroupByConversationId(principal.getId(), conversationId, request);
        return Result.success(group);
    }

    /**
     * 添加群成员
     */
    @PostMapping("/{conversationId}/group-members")
    public Result<Void> addGroupMembers(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long conversationId,
            @RequestBody Map<String, List<Long>> request) {
        List<Long> memberIds = request.get("memberIds");
        groupService.addMembersByConversationId(principal.getId(), conversationId, memberIds);
        return Result.success();
    }

    /**
     * 移除群成员
     */
    @DeleteMapping("/{conversationId}/group-members/{memberId}")
    public Result<Void> removeGroupMember(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long conversationId,
            @PathVariable Long memberId) {
        groupService.removeMemberByConversationId(principal.getId(), conversationId, memberId);
        return Result.success();
    }

    /**
     * 退出群组
     */
    @PostMapping("/{conversationId}/leave")
    public Result<Void> leaveGroup(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long conversationId) {
        groupService.leaveGroupByConversationId(principal.getId(), conversationId);
        return Result.success();
    }

    /**
     * 解散群组
     */
    @DeleteMapping("/{conversationId}/group")
    public Result<Void> dissolveGroup(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long conversationId) {
        groupService.dissolveGroupByConversationId(principal.getId(), conversationId);
        return Result.success();
    }

    /**
     * 检查当前用户是否是群主或管理员
     */
    @GetMapping("/{conversationId}/is-admin")
    public Result<Boolean> isAdmin(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long conversationId) {
        boolean isAdmin = groupService.isOwnerOrAdminByConversationId(principal.getId(), conversationId);
        return Result.success(isAdmin);
    }
}

package com.im.core.controller;

import com.im.common.result.Result;
import com.im.core.dto.request.CreateAnnouncementRequest;
import com.im.core.dto.request.CreateGroupRequest;
import com.im.core.dto.request.UpdateGroupRequest;
import com.im.core.dto.response.GroupAnnouncementResponse;
import com.im.core.dto.response.GroupMemberResponse;
import com.im.core.dto.response.GroupResponse;
import com.im.core.security.UserPrincipal;
import com.im.core.service.GroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 群组控制器
 */
@RestController
@RequestMapping("/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;

    /**
     * 创建群组
     */
    @PostMapping
    public Result<GroupResponse> createGroup(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateGroupRequest request) {
        GroupResponse response = groupService.createGroup(principal.getId(), request);
        return Result.success(response);
    }

    /**
     * 获取群组详情
     */
    @GetMapping("/{groupId}")
    public Result<GroupResponse> getGroup(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long groupId) {
        GroupResponse response = groupService.getGroup(principal.getId(), groupId);
        return Result.success(response);
    }

    /**
     * 获取用户加入的群组列表
     */
    @GetMapping
    public Result<List<GroupResponse>> getUserGroups(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<GroupResponse> groups = groupService.getUserGroups(principal.getId());
        return Result.success(groups);
    }

    /**
     * 更新群组信息
     */
    @PutMapping("/{groupId}")
    public Result<GroupResponse> updateGroup(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long groupId,
            @Valid @RequestBody UpdateGroupRequest request) {
        GroupResponse response = groupService.updateGroup(principal.getId(), groupId, request);
        return Result.success(response);
    }

    /**
     * 解散群组
     */
    @DeleteMapping("/{groupId}")
    public Result<Void> dissolveGroup(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long groupId) {
        groupService.dissolveGroup(principal.getId(), groupId);
        return Result.success();
    }

    /**
     * 添加群成员
     */
    @PostMapping("/{groupId}/members")
    public Result<Void> addMembers(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long groupId,
            @RequestBody List<Long> memberIds) {
        groupService.addMembers(principal.getId(), groupId, memberIds);
        return Result.success();
    }

    /**
     * 移除群成员
     */
    @DeleteMapping("/{groupId}/members/{memberId}")
    public Result<Void> removeMember(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long groupId,
            @PathVariable Long memberId) {
        groupService.removeMember(principal.getId(), groupId, memberId);
        return Result.success();
    }

    /**
     * 退出群组
     */
    @PostMapping("/{groupId}/leave")
    public Result<Void> leaveGroup(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long groupId) {
        groupService.leaveGroup(principal.getId(), groupId);
        return Result.success();
    }

    /**
     * 获取群成员列表
     */
    @GetMapping("/{groupId}/members")
    public Result<List<GroupMemberResponse>> getGroupMembers(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long groupId) {
        List<GroupMemberResponse> members = groupService.getGroupMembers(principal.getId(), groupId);
        return Result.success(members);
    }

    /**
     * 转让群主
     */
    @PostMapping("/{groupId}/transfer")
    public Result<Void> transferOwner(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long groupId,
            @RequestParam Long newOwnerId) {
        groupService.transferOwner(principal.getId(), groupId, newOwnerId);
        return Result.success();
    }

    /**
     * 设置管理员
     */
    @PostMapping("/{groupId}/admin/{memberId}")
    public Result<Void> setAdmin(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long groupId,
            @PathVariable Long memberId,
            @RequestParam boolean isAdmin) {
        groupService.setAdmin(principal.getId(), groupId, memberId, isAdmin);
        return Result.success();
    }

    /**
     * 设置群昵称
     */
    @PutMapping("/{groupId}/nickname")
    public Result<Void> setMemberNickname(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long groupId,
            @RequestParam String nickname) {
        groupService.setMemberNickname(principal.getId(), groupId, nickname);
        return Result.success();
    }

    /**
     * 创建群公告
     */
    @PostMapping("/{groupId}/announcements")
    public Result<GroupAnnouncementResponse> createAnnouncement(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long groupId,
            @Valid @RequestBody CreateAnnouncementRequest request) {
        GroupAnnouncementResponse response = groupService.createAnnouncement(principal.getId(), groupId, request);
        return Result.success(response);
    }

    /**
     * 获取群公告列表
     */
    @GetMapping("/{groupId}/announcements")
    public Result<List<GroupAnnouncementResponse>> getAnnouncements(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long groupId) {
        List<GroupAnnouncementResponse> announcements = groupService.getAnnouncements(principal.getId(), groupId);
        return Result.success(announcements);
    }

    /**
     * 删除群公告
     */
    @DeleteMapping("/{groupId}/announcements/{announcementId}")
    public Result<Void> deleteAnnouncement(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long groupId,
            @PathVariable Long announcementId) {
        groupService.deleteAnnouncement(principal.getId(), groupId, announcementId);
        return Result.success();
    }

    /**
     * 置顶群公告
     */
    @PutMapping("/{groupId}/announcements/{announcementId}/pin")
    public Result<Void> pinAnnouncement(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long groupId,
            @PathVariable Long announcementId,
            @RequestParam boolean isPinned) {
        groupService.pinAnnouncement(principal.getId(), groupId, announcementId, isPinned);
        return Result.success();
    }
}

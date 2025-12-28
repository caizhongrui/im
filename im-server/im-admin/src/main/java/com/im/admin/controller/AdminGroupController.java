package com.im.admin.controller;

import com.im.admin.dto.request.GroupQueryRequest;
import com.im.admin.dto.response.AdminGroupResponse;
import com.im.admin.dto.response.PageResponse;
import com.im.admin.service.AdminGroupService;
import com.im.common.result.Result;
import com.im.core.dto.response.GroupMemberResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 管理后台 - 群组管理控制器
 */
@Tag(name = "管理后台 - 群组管理")
@RestController
@RequestMapping("/admin/groups")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminGroupController {

    private final AdminGroupService adminGroupService;

    @Operation(summary = "分页查询群组")
    @GetMapping
    public Result<PageResponse<AdminGroupResponse>> queryGroups(GroupQueryRequest request) {
        return Result.success(adminGroupService.queryGroups(request));
    }

    @Operation(summary = "获取群组详情")
    @GetMapping("/{groupId}")
    public Result<AdminGroupResponse> getGroupDetail(
            @Parameter(description = "群组ID") @PathVariable Long groupId) {
        return Result.success(adminGroupService.getGroupDetail(groupId));
    }

    @Operation(summary = "获取群组成员列表")
    @GetMapping("/{groupId}/members")
    public Result<List<GroupMemberResponse>> getGroupMembers(
            @Parameter(description = "群组ID") @PathVariable Long groupId) {
        return Result.success(adminGroupService.getGroupMembers(groupId));
    }

    @Operation(summary = "解散群组")
    @PostMapping("/{groupId}/dissolve")
    public Result<Void> dissolveGroup(
            @Parameter(description = "群组ID") @PathVariable Long groupId,
            @RequestBody Map<String, String> body) {
        String reason = body.getOrDefault("reason", "");
        adminGroupService.dissolveGroup(groupId, reason);
        return Result.success();
    }

    @Operation(summary = "转让群主")
    @PostMapping("/{groupId}/transfer-owner")
    public Result<Void> transferOwner(
            @Parameter(description = "群组ID") @PathVariable Long groupId,
            @RequestBody Map<String, Long> body) {
        Long newOwnerId = body.get("newOwnerId");
        adminGroupService.transferOwner(groupId, newOwnerId);
        return Result.success();
    }

    @Operation(summary = "移除群成员")
    @DeleteMapping("/{groupId}/members/{memberId}")
    public Result<Void> removeMember(
            @Parameter(description = "群组ID") @PathVariable Long groupId,
            @Parameter(description = "成员ID") @PathVariable Long memberId) {
        adminGroupService.removeMember(groupId, memberId);
        return Result.success();
    }

    @Operation(summary = "添加群成员")
    @PostMapping("/{groupId}/members")
    public Result<Void> addMember(
            @Parameter(description = "群组ID") @PathVariable Long groupId,
            @RequestBody Map<String, Long> body) {
        Long userId = body.get("userId");
        adminGroupService.addMember(groupId, userId);
        return Result.success();
    }

    @Operation(summary = "创建群组")
    @PostMapping
    public Result<AdminGroupResponse> createGroup(@RequestBody Map<String, Object> body) {
        String name = (String) body.get("name");
        Long ownerId = Long.valueOf(body.get("ownerId").toString());
        @SuppressWarnings("unchecked")
        List<Long> memberIds = body.get("memberIds") != null
                ? ((List<Number>) body.get("memberIds")).stream()
                        .map(Number::longValue)
                        .collect(java.util.stream.Collectors.toList())
                : null;
        return Result.success(adminGroupService.createGroup(name, ownerId, memberIds));
    }

    @Operation(summary = "获取群组统计")
    @GetMapping("/stats")
    public Result<Map<String, Long>> getGroupStats() {
        return Result.success(Map.of(
                "total", adminGroupService.countGroups(),
                "todayNew", adminGroupService.countTodayNewGroups()
        ));
    }
}

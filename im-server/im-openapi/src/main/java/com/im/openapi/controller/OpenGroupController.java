package com.im.openapi.controller;

import com.im.common.result.Result;
import com.im.core.dto.response.GroupMemberResponse;
import com.im.openapi.dto.request.OpenCreateGroupRequest;
import com.im.openapi.dto.response.OpenGroupResponse;
import com.im.openapi.service.OpenGroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 开放平台 - 群组管理 API
 *
 * 需要 OAuth 2.0 访问令牌认证
 * 路径前缀: /open/api/groups
 * 逻辑与管理后台 AdminGroupController 保持一致
 */
@Slf4j
@RestController
@RequestMapping("/open/api/groups")
@RequiredArgsConstructor
public class OpenGroupController {

    private final OpenGroupService openGroupService;

    /**
     * 创建群组
     *
     * 需要 scope: group:write
     */
    @PostMapping
    public Result<OpenGroupResponse> createGroup(@Valid @RequestBody OpenCreateGroupRequest request) {
        OpenGroupResponse response = openGroupService.createGroup(
                request.getName(),
                request.getOwnerId(),
                request.getMemberIds()
        );
        return Result.success(response);
    }

    /**
     * 获取群组详情
     *
     * 需要 scope: group:read
     */
    @GetMapping("/{groupId}")
    public Result<OpenGroupResponse> getGroup(@PathVariable Long groupId) {
        OpenGroupResponse response = openGroupService.getGroupById(groupId);
        return Result.success(response);
    }

    /**
     * 搜索群组
     *
     * 需要 scope: group:read
     */
    @GetMapping("/search")
    public Result<List<OpenGroupResponse>> searchGroups(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<OpenGroupResponse> result = openGroupService.searchGroups(keyword, page, size);
        return Result.success(result);
    }

    /**
     * 获取群成员列表
     *
     * 需要 scope: group:read
     */
    @GetMapping("/{groupId}/members")
    public Result<List<GroupMemberResponse>> getGroupMembers(@PathVariable Long groupId) {
        List<GroupMemberResponse> members = openGroupService.getGroupMembers(groupId);
        return Result.success(members);
    }

    /**
     * 添加群成员（单个）
     *
     * 需要 scope: group:write
     */
    @PostMapping("/{groupId}/members")
    public Result<Void> addMember(
            @PathVariable Long groupId,
            @RequestBody Map<String, Object> body) {
        Object userIdObj = body.get("userId");
        Object memberIdsObj = body.get("memberIds");

        if (memberIdsObj != null && memberIdsObj instanceof List) {
            // 批量添加
            @SuppressWarnings("unchecked")
            List<Long> memberIds = ((List<Number>) memberIdsObj).stream()
                    .map(Number::longValue)
                    .toList();
            openGroupService.addMembers(groupId, memberIds);
        } else if (userIdObj != null) {
            // 单个添加
            Long userId = userIdObj instanceof Number
                    ? ((Number) userIdObj).longValue()
                    : Long.parseLong(userIdObj.toString());
            openGroupService.addMember(groupId, userId);
        } else {
            return Result.fail("请提供 userId 或 memberIds 参数");
        }
        return Result.success();
    }

    /**
     * 移除群成员
     *
     * 需要 scope: group:write
     */
    @DeleteMapping("/{groupId}/members/{memberId}")
    public Result<Void> removeMember(
            @PathVariable Long groupId,
            @PathVariable Long memberId) {
        openGroupService.removeMember(groupId, memberId);
        return Result.success();
    }

    /**
     * 解散群组
     *
     * 需要 scope: group:write
     */
    @PostMapping("/{groupId}/dissolve")
    public Result<Void> dissolveGroup(
            @PathVariable Long groupId,
            @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.getOrDefault("reason", "") : "";
        openGroupService.dissolveGroup(groupId, reason);
        return Result.success();
    }

    /**
     * 转让群主
     *
     * 需要 scope: group:write
     */
    @PostMapping("/{groupId}/transfer-owner")
    public Result<Void> transferOwner(
            @PathVariable Long groupId,
            @RequestBody Map<String, Long> body) {
        Long newOwnerId = body.get("newOwnerId");
        if (newOwnerId == null) {
            return Result.fail("请提供 newOwnerId 参数");
        }
        openGroupService.transferOwner(groupId, newOwnerId);
        return Result.success();
    }
}

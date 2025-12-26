package com.im.core.controller;

import com.im.common.result.Result;
import com.im.core.dto.response.FriendRequestResponse;
import com.im.core.dto.response.UserResponse;
import com.im.core.security.UserPrincipal;
import com.im.core.service.FriendService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 好友控制器
 */
@RestController
@RequestMapping("/friends")
@RequiredArgsConstructor
public class FriendController {

    private final FriendService friendService;

    /**
     * 获取好友列表
     */
    @GetMapping
    public Result<List<UserResponse>> getFriends(@AuthenticationPrincipal UserPrincipal principal) {
        List<UserResponse> friends = friendService.getFriends(principal.getId());
        return Result.success(friends);
    }

    /**
     * 获取待处理的好友申请
     */
    @GetMapping("/requests")
    public Result<List<FriendRequestResponse>> getPendingRequests(@AuthenticationPrincipal UserPrincipal principal) {
        List<FriendRequestResponse> requests = friendService.getPendingRequests(principal.getId());
        return Result.success(requests);
    }

    /**
     * 发送好友申请
     */
    @PostMapping("/request/{targetUserId}")
    public Result<Void> sendFriendRequest(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long targetUserId,
            @RequestBody(required = false) Map<String, String> body) {
        String message = body != null ? body.get("message") : null;
        friendService.sendFriendRequest(principal.getId(), targetUserId, message);
        return Result.success();
    }

    /**
     * 接受好友申请
     */
    @PostMapping("/requests/{requestId}/accept")
    public Result<Void> acceptFriendRequest(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long requestId) {
        friendService.acceptFriendRequest(principal.getId(), requestId);
        return Result.success();
    }

    /**
     * 拒绝好友申请
     */
    @PostMapping("/requests/{requestId}/reject")
    public Result<Void> rejectFriendRequest(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long requestId) {
        friendService.rejectFriendRequest(principal.getId(), requestId);
        return Result.success();
    }

    /**
     * 删除好友
     */
    @DeleteMapping("/{friendId}")
    public Result<Void> deleteFriend(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long friendId) {
        friendService.deleteFriend(principal.getId(), friendId);
        return Result.success();
    }

    /**
     * 修改好友备注
     */
    @PutMapping("/{friendId}/remark")
    public Result<Void> updateRemark(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long friendId,
            @RequestBody Map<String, String> body) {
        String remark = body.get("remark");
        friendService.updateRemark(principal.getId(), friendId, remark);
        return Result.success();
    }
}

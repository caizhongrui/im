package com.im.core.service.impl;

import com.im.common.exception.BusinessException;
import com.im.common.service.WebSocketPushService;
import com.im.core.dto.response.FriendRequestResponse;
import com.im.core.dto.response.UserResponse;
import com.im.domain.entity.FriendRequest;
import com.im.domain.entity.Friendship;
import com.im.domain.entity.User;
import com.im.domain.mapper.FriendRequestMapper;
import com.im.domain.mapper.FriendshipMapper;
import com.im.domain.mapper.UserMapper;
import com.im.core.service.FriendService;
import com.im.core.service.OnlineStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 好友服务实现
 */
@Service
@RequiredArgsConstructor
public class FriendServiceImpl implements FriendService {

    private static final String TYPE_FRIEND_REQUEST = "FRIEND_REQUEST";
    private static final String TYPE_FRIEND_ACCEPTED = "FRIEND_ACCEPTED";
    private static final String TYPE_FRIEND_REJECTED = "FRIEND_REJECTED";

    private final FriendshipMapper friendshipMapper;
    private final FriendRequestMapper friendRequestMapper;
    private final UserMapper userMapper;
    private final WebSocketPushService webSocketPushService;
    private final OnlineStatusService onlineStatusService;

    @Override
    public List<UserResponse> getFriends(Long userId) {
        List<User> friends = friendshipMapper.findFriends(userId);
        // 批量查询在线状态
        List<Long> friendIds = friends.stream().map(User::getId).collect(Collectors.toList());
        Map<Long, Boolean> onlineStatusMap = onlineStatusService.getOnlineStatus(friendIds);

        return friends.stream()
                .map(friend -> UserResponse.fromEntity(friend, onlineStatusMap.getOrDefault(friend.getId(), false)))
                .collect(Collectors.toList());
    }

    @Override
    public List<FriendRequestResponse> getPendingRequests(Long userId) {
        List<FriendRequest> requests = friendRequestMapper.findPendingRequests(userId);
        return requests.stream()
                .map(request -> {
                    User fromUser = userMapper.selectById(request.getFromUserId());
                    return FriendRequestResponse.fromEntity(request, fromUser);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void sendFriendRequest(Long userId, Long targetUserId, String message) {
        if (userId.equals(targetUserId)) {
            throw new BusinessException("不能添加自己为好友");
        }

        // 检查目标用户是否存在
        User targetUser = userMapper.selectById(targetUserId);
        if (targetUser == null) {
            throw new BusinessException("用户不存在");
        }

        // 检查是否已经是好友
        Friendship existing = friendshipMapper.findByUserIdAndFriendId(userId, targetUserId);
        if (existing != null && Friendship.STATUS_ACCEPTED.equals(existing.getStatus())) {
            throw new BusinessException("已经是好友了");
        }

        // 检查是否已有待处理的申请
        FriendRequest pendingRequest = friendRequestMapper.findPendingRequest(userId, targetUserId);
        if (pendingRequest != null) {
            throw new BusinessException("已发送过好友申请，请等待对方处理");
        }

        // 创建好友申请
        FriendRequest request = new FriendRequest();
        request.setFromUserId(userId);
        request.setToUserId(targetUserId);
        request.setMessage(message);
        request.setStatus(FriendRequest.STATUS_PENDING);
        friendRequestMapper.insert(request);

        // 获取申请人信息并推送给被申请方
        User fromUser = userMapper.selectById(userId);
        FriendRequestResponse response = FriendRequestResponse.fromEntity(request, fromUser);
        webSocketPushService.pushToUser(targetUserId, TYPE_FRIEND_REQUEST, response);
    }

    @Override
    @Transactional
    public void acceptFriendRequest(Long userId, Long requestId) {
        FriendRequest request = friendRequestMapper.selectById(requestId);
        if (request == null || !request.getToUserId().equals(userId)) {
            throw new BusinessException("好友申请不存在");
        }

        if (!FriendRequest.STATUS_PENDING.equals(request.getStatus())) {
            throw new BusinessException("该申请已处理");
        }

        // 更新申请状态
        request.setStatus(FriendRequest.STATUS_ACCEPTED);
        friendRequestMapper.updateById(request);

        // 创建双向好友关系
        createFriendship(userId, request.getFromUserId());
        createFriendship(request.getFromUserId(), userId);

        // 推送通知给申请方
        User acceptUser = userMapper.selectById(userId);
        Map<String, Object> data = new HashMap<>();
        data.put("requestId", request.getId());
        data.put("user", UserResponse.fromEntity(acceptUser));
        webSocketPushService.pushToUser(request.getFromUserId(), TYPE_FRIEND_ACCEPTED, data);
    }

    @Override
    @Transactional
    public void rejectFriendRequest(Long userId, Long requestId) {
        FriendRequest request = friendRequestMapper.selectById(requestId);
        if (request == null || !request.getToUserId().equals(userId)) {
            throw new BusinessException("好友申请不存在");
        }

        if (!FriendRequest.STATUS_PENDING.equals(request.getStatus())) {
            throw new BusinessException("该申请已处理");
        }

        request.setStatus(FriendRequest.STATUS_REJECTED);
        friendRequestMapper.updateById(request);

        // 推送通知给申请方
        User rejectUser = userMapper.selectById(userId);
        Map<String, Object> data = new HashMap<>();
        data.put("requestId", request.getId());
        data.put("user", UserResponse.fromEntity(rejectUser));
        webSocketPushService.pushToUser(request.getFromUserId(), TYPE_FRIEND_REJECTED, data);
    }

    @Override
    @Transactional
    public void deleteFriend(Long userId, Long friendId) {
        Friendship friendship = friendshipMapper.findByUserIdAndFriendId(userId, friendId);
        if (friendship == null) {
            throw new BusinessException("好友关系不存在");
        }

        // 删除双向好友关系
        friendship.setDeleted(true);
        friendshipMapper.updateById(friendship);

        Friendship reverseFriendship = friendshipMapper.findByUserIdAndFriendId(friendId, userId);
        if (reverseFriendship != null) {
            reverseFriendship.setDeleted(true);
            friendshipMapper.updateById(reverseFriendship);
        }
    }

    @Override
    public void updateRemark(Long userId, Long friendId, String remark) {
        Friendship friendship = friendshipMapper.findByUserIdAndFriendId(userId, friendId);
        if (friendship == null) {
            throw new BusinessException("好友关系不存在");
        }

        friendship.setRemark(remark);
        friendshipMapper.updateById(friendship);
    }

    private void createFriendship(Long userId, Long friendId) {
        Friendship existing = friendshipMapper.findByUserIdAndFriendId(userId, friendId);
        if (existing != null) {
            existing.setStatus(Friendship.STATUS_ACCEPTED);
            existing.setDeleted(false);
            friendshipMapper.updateById(existing);
        } else {
            Friendship friendship = new Friendship();
            friendship.setUserId(userId);
            friendship.setFriendId(friendId);
            friendship.setStatus(Friendship.STATUS_ACCEPTED);
            friendshipMapper.insert(friendship);
        }
    }
}

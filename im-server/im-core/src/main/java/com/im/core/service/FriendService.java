package com.im.core.service;

import com.im.core.dto.response.FriendRequestResponse;
import com.im.core.dto.response.UserResponse;

import java.util.List;

/**
 * 好友服务接口
 */
public interface FriendService {

    /**
     * 获取好友列表
     */
    List<UserResponse> getFriends(Long userId);

    /**
     * 获取待处理的好友申请
     */
    List<FriendRequestResponse> getPendingRequests(Long userId);

    /**
     * 发送好友申请
     */
    void sendFriendRequest(Long userId, Long targetUserId, String message);

    /**
     * 接受好友申请
     */
    void acceptFriendRequest(Long userId, Long requestId);

    /**
     * 拒绝好友申请
     */
    void rejectFriendRequest(Long userId, Long requestId);

    /**
     * 删除好友
     */
    void deleteFriend(Long userId, Long friendId);

    /**
     * 修改好友备注
     */
    void updateRemark(Long userId, Long friendId, String remark);
}

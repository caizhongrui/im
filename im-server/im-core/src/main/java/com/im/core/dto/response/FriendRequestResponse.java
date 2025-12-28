package com.im.core.dto.response;

import com.im.domain.entity.FriendRequest;
import com.im.domain.entity.User;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 好友申请响应
 */
@Data
@Builder
public class FriendRequestResponse {

    private Long id;
    private Long fromUserId;
    private String fromUserNickname;
    private String fromUserAvatar;
    private String message;
    private String status;
    private LocalDateTime createdAt;

    /**
     * 从实体转换
     */
    public static FriendRequestResponse fromEntity(FriendRequest request, User fromUser) {
        if (request == null) return null;
        return FriendRequestResponse.builder()
                .id(request.getId())
                .fromUserId(request.getFromUserId())
                .fromUserNickname(fromUser != null ? fromUser.getNickname() : null)
                .fromUserAvatar(fromUser != null ? fromUser.getAvatar() : null)
                .message(request.getMessage())
                .status(request.getStatus())
                .createdAt(request.getCreatedAt())
                .build();
    }
}

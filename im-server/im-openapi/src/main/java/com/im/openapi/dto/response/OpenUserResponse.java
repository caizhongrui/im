package com.im.openapi.dto.response;

import com.im.core.entity.User;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 开放 API - 用户响应
 */
@Data
@Builder
public class OpenUserResponse {

    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String email;
    private String phone;
    private String status;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createdAt;

    /**
     * 从实体转换
     */
    public static OpenUserResponse fromEntity(User user) {
        if (user == null) return null;
        return OpenUserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .email(user.getEmail())
                .phone(user.getPhone())
                .status(user.getStatus())
                .lastLoginTime(user.getLastLoginTime())
                .createdAt(user.getCreatedAt())
                .build();
    }
}

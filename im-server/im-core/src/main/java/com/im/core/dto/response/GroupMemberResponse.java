package com.im.core.dto.response;

import com.im.domain.entity.ConversationMember;
import com.im.domain.entity.User;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 群成员响应
 */
@Data
@Builder
public class GroupMemberResponse {

    private Long userId;
    private String nickname;
    private String avatar;
    private String role;
    private String groupNickname;
    private LocalDateTime joinTime;

    /**
     * 从实体转换
     */
    public static GroupMemberResponse fromEntity(ConversationMember member, User user) {
        return GroupMemberResponse.builder()
                .userId(user.getId())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .role(member.getRole())
                .groupNickname(member.getNickname())
                .joinTime(member.getJoinTime())
                .build();
    }
}

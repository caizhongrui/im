package com.im.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.im.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 会话成员实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("im_conversation_member")
public class ConversationMember extends BaseEntity {

    /**
     * 会话ID
     */
    private Long conversationId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 角色
     */
    private String role;

    /**
     * 群内昵称
     */
    private String nickname;

    /**
     * 加入时间
     */
    private LocalDateTime joinTime;

    /**
     * 是否免打扰
     */
    private Boolean isMuted;

    /**
     * 是否置顶
     */
    private Boolean isPinned;

    /**
     * 未读消息数
     */
    private Integer unreadCount;

    /**
     * 最后已读消息ID
     */
    private Long lastReadMessageId;

    // 角色常量
    public static final String ROLE_OWNER = "OWNER";     // 群主
    public static final String ROLE_ADMIN = "ADMIN";     // 管理员
    public static final String ROLE_MEMBER = "MEMBER";   // 成员
}

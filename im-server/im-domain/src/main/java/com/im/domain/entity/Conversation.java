package com.im.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.im.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 会话实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("im_conversation")
public class Conversation extends BaseEntity {

    /**
     * 会话类型
     */
    private String type;

    /**
     * 会话名称
     */
    private String name;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 创建者ID
     */
    private Long ownerId;

    /**
     * 最后消息ID
     */
    private Long lastMessageId;

    /**
     * 最后消息时间
     */
    private LocalDateTime lastMessageTime;

    // 会话类型常量
    public static final String TYPE_PRIVATE = "PRIVATE";   // 私聊
    public static final String TYPE_GROUP = "GROUP";       // 群聊
    public static final String TYPE_PROJECT = "PROJECT";   // 项目群
}

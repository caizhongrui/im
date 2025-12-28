package com.im.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.im.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @提醒记录实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("im_mention_record")
public class MentionRecord extends BaseEntity {

    /**
     * 会话ID
     */
    private Long conversationId;

    /**
     * 消息ID
     */
    private Long messageId;

    /**
     * 被@的用户ID
     */
    private Long mentionedUserId;

    /**
     * 发送者ID
     */
    private Long senderId;

    /**
     * 是否已读
     */
    private Boolean isRead;

    /**
     * 阅读时间
     */
    private LocalDateTime readTime;
}

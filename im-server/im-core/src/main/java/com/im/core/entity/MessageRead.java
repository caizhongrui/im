package com.im.core.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息已读状态实体
 */
@Data
@TableName("im_message_read")
public class MessageRead {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 消息ID
     */
    private Long messageId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 已读时间
     */
    private LocalDateTime readTime;
}

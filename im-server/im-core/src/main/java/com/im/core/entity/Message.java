package com.im.core.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.im.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "im_message", autoResultMap = true)
public class Message extends BaseEntity {

    /**
     * 会话ID
     */
    private Long conversationId;

    /**
     * 发送者ID
     */
    private Long senderId;

    /**
     * 消息类型
     */
    private String type;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 回复消息ID
     */
    private Long replyToId;

    /**
     * @用户ID列表
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> atUserIds;

    /**
     * 消息状态
     */
    private String status;

    /**
     * 发送时间
     */
    private LocalDateTime sendTime;

    // 消息类型常量
    public static final String TYPE_TEXT = "TEXT";       // 文本
    public static final String TYPE_IMAGE = "IMAGE";     // 图片
    public static final String TYPE_FILE = "FILE";       // 文件
    public static final String TYPE_CODE = "CODE";       // 代码
    public static final String TYPE_SYSTEM = "SYSTEM";   // 系统消息

    // 消息状态常量
    public static final String STATUS_SENDING = "SENDING";     // 发送中
    public static final String STATUS_SENT = "SENT";           // 已发送
    public static final String STATUS_DELIVERED = "DELIVERED"; // 已送达
    public static final String STATUS_READ = "READ";           // 已读
    public static final String STATUS_REVOKED = "REVOKED";     // 已撤回
    public static final String STATUS_FAILED = "FAILED";       // 发送失败
}

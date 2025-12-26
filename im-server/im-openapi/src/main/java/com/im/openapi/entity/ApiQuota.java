package com.im.openapi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * API 调用配额实体
 */
@Data
@TableName("im_api_quota")
public class ApiQuota {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 客户端 ID
     */
    private String clientId;

    /**
     * 配额类型
     */
    private String quotaType;

    /**
     * 最大调用次数
     */
    private Long maxCalls;

    /**
     * 当前调用次数
     */
    private Long currentCalls;

    /**
     * 重置时间
     */
    private LocalDateTime resetTime;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    // 配额类型常量
    public static final String TYPE_DAILY = "DAILY";        // 每日
    public static final String TYPE_MONTHLY = "MONTHLY";    // 每月
    public static final String TYPE_MINUTE = "MINUTE";      // 每分钟

    /**
     * 检查是否超额
     */
    public boolean isExceeded() {
        return currentCalls >= maxCalls;
    }

    /**
     * 检查是否需要重置
     */
    public boolean needsReset() {
        return LocalDateTime.now().isAfter(resetTime);
    }
}

package com.im.openapi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * API 调用日志实体
 */
@Data
@TableName("im_api_call_log")
public class ApiCallLog {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 客户端 ID
     */
    private String clientId;

    /**
     * 用户 ID
     */
    private Long userId;

    /**
     * API 路径
     */
    private String apiPath;

    /**
     * 请求方法
     */
    private String method;

    /**
     * 请求参数
     */
    private String requestParams;

    /**
     * 响应码
     */
    private Integer responseCode;

    /**
     * 响应时间（毫秒）
     */
    private Integer responseTime;

    /**
     * IP 地址
     */
    private String ipAddress;

    /**
     * User-Agent
     */
    private String userAgent;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}

package com.im.admin.dto.request;

import lombok.Data;

/**
 * 操作日志查询请求
 */
@Data
public class AuditLogQueryRequest {

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页数量
     */
    private Integer size = 20;

    /**
     * 操作者用户名
     */
    private String operatorName;

    /**
     * 操作类型
     */
    private String action;

    /**
     * 操作模块
     */
    private String module;

    /**
     * 目标类型
     */
    private String targetType;

    /**
     * 操作结果
     */
    private String result;

    /**
     * 开始时间
     */
    private String startTime;

    /**
     * 结束时间
     */
    private String endTime;
}

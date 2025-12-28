package com.im.admin.dto.request;

import lombok.Data;

/**
 * API 调用日志查询请求
 */
@Data
public class ApiLogQueryRequest {

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页数量
     */
    private Integer size = 20;

    /**
     * 客户端 ID
     */
    private String clientId;

    /**
     * API 路径
     */
    private String apiPath;

    /**
     * 请求方法
     */
    private String method;

    /**
     * 响应码
     */
    private Integer responseCode;

    /**
     * 开始时间
     */
    private String startTime;

    /**
     * 结束时间
     */
    private String endTime;
}

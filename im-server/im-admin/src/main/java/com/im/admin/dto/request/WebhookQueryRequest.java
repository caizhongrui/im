package com.im.admin.dto.request;

import lombok.Data;

/**
 * Webhook 查询请求
 */
@Data
public class WebhookQueryRequest {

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
     * URL 关键字
     */
    private String url;

    /**
     * 事件类型
     */
    private String event;

    /**
     * 是否启用
     */
    private Boolean enabled;
}

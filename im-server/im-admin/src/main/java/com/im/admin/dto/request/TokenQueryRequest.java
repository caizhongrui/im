package com.im.admin.dto.request;

import lombok.Data;

/**
 * Token 查询请求
 */
@Data
public class TokenQueryRequest {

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
     * 用户 ID
     */
    private Long userId;

    /**
     * 是否只显示有效的
     */
    private Boolean validOnly = true;
}

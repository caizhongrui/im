package com.im.admin.dto.request;

import lombok.Data;

/**
 * 管理员查询请求
 */
@Data
public class AdminQueryRequest {

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页数量
     */
    private Integer size = 20;

    /**
     * 用户名
     */
    private String username;

    /**
     * 角色
     */
    private String role;

    /**
     * 状态
     */
    private String status;
}

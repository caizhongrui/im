package com.im.admin.dto.request;

import lombok.Data;

import java.time.LocalDate;

/**
 * 接入方查询请求
 */
@Data
public class ClientQueryRequest {

    /**
     * 关键词搜索（名称、client_id）
     */
    private String keyword;

    /**
     * 状态: 0-待审核, 1-正常, 2-禁用
     */
    private Integer status;

    /**
     * 创建时间开始
     */
    private LocalDate startDate;

    /**
     * 创建时间结束
     */
    private LocalDate endDate;

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页大小
     */
    private Integer size = 20;
}

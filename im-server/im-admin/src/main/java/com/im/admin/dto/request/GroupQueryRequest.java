package com.im.admin.dto.request;

import lombok.Data;

import java.time.LocalDate;

/**
 * 群组查询请求
 */
@Data
public class GroupQueryRequest {

    /**
     * 关键词（群名称模糊搜索）
     */
    private String keyword;

    /**
     * 群名称（模糊搜索）
     */
    private String name;

    /**
     * 群主ID
     */
    private Long ownerId;

    /**
     * 群类型
     */
    private String type;

    /**
     * 开始日期
     */
    private LocalDate startDate;

    /**
     * 结束日期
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

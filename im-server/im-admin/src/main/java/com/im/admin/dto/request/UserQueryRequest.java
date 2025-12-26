package com.im.admin.dto.request;

import lombok.Data;

import java.time.LocalDate;

/**
 * 用户查询请求
 */
@Data
public class UserQueryRequest {

    /**
     * 关键词（用户名、昵称、邮箱、手机号模糊搜索）
     */
    private String keyword;

    /**
     * 用户名（模糊搜索）
     */
    private String username;

    /**
     * 昵称（模糊搜索）
     */
    private String nickname;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 状态
     */
    private String status;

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

package com.im.admin.dto.request;

import lombok.Data;

/**
 * 更新管理员请求
 */
@Data
public class UpdateAdminRequest {

    /**
     * 昵称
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
     * 角色
     */
    private String role;

    /**
     * 新密码（可选）
     */
    private String password;
}

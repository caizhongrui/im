package com.im.openapi.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 开放 API - 更新用户请求
 */
@Data
public class OpenUpdateUserRequest {

    /**
     * 昵称
     */
    @Size(max = 50, message = "昵称最多50个字符")
    private String nickname;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 邮箱
     */
    @Email(message = "邮箱格式不正确")
    private String email;

    /**
     * 手机号
     */
    private String phone;
}

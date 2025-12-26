package com.im.openapi.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 创建 OAuth 客户端请求
 */
@Data
public class CreateClientRequest {

    /**
     * 应用名称
     */
    @NotBlank(message = "应用名称不能为空")
    @Size(max = 100, message = "应用名称不能超过100字符")
    private String name;

    /**
     * 应用描述
     */
    @Size(max = 500, message = "应用描述不能超过500字符")
    private String description;

    /**
     * Logo URL
     */
    private String logo;

    /**
     * 主页 URL
     */
    private String homepageUrl;

    /**
     * 回调 URL 列表
     */
    private List<String> callbackUrls;

    /**
     * 申请的权限范围
     */
    private List<String> scopes;
}

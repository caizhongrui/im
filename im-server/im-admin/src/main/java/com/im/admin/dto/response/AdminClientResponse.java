package com.im.admin.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理后台接入方响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminClientResponse {

    /**
     * ID
     */
    private Long id;

    /**
     * 客户端ID
     */
    private String clientId;

    /**
     * 应用名称
     */
    private String name;

    /**
     * 应用描述
     */
    private String description;

    /**
     * Logo URL
     */
    private String logo;

    /**
     * 主页URL
     */
    private String homepageUrl;

    /**
     * 回调URL列表
     */
    private List<String> callbackUrls;

    /**
     * 所有者ID
     */
    private Long ownerId;

    /**
     * 所有者名称
     */
    private String ownerName;

    /**
     * 状态: PENDING-待审核, APPROVED-正常, DISABLED-禁用, REJECTED-已拒绝
     */
    private String status;

    /**
     * 状态文本
     */
    private String statusText;

    /**
     * 权限范围
     */
    private List<String> scopes;

    /**
     * API调用总数
     */
    private Long apiCallCount;

    /**
     * 今日调用数
     */
    private Long todayCallCount;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}

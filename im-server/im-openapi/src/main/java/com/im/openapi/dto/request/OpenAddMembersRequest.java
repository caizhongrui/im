package com.im.openapi.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 开放 API - 添加群成员请求
 */
@Data
public class OpenAddMembersRequest {

    /**
     * 成员ID列表
     */
    @NotEmpty(message = "成员列表不能为空")
    private List<Long> memberIds;
}

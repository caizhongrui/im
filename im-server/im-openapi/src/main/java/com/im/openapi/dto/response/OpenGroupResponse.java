package com.im.openapi.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 开放 API - 群组响应
 */
@Data
@Builder
public class OpenGroupResponse {

    private Long id;
    private Long conversationId;
    private String name;
    private String avatar;
    private Long ownerId;
    private String ownerName;
    private Integer memberCount;
    private LocalDateTime createdAt;
}

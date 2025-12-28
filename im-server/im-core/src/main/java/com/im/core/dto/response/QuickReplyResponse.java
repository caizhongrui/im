package com.im.core.dto.response;

import com.im.domain.entity.QuickReply;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 快捷回复响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuickReplyResponse {

    /**
     * ID
     */
    private Long id;

    /**
     * 回复内容
     */
    private String content;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 从实体转换
     */
    public static QuickReplyResponse fromEntity(QuickReply quickReply) {
        return QuickReplyResponse.builder()
                .id(quickReply.getId())
                .content(quickReply.getContent())
                .sortOrder(quickReply.getSortOrder())
                .createdAt(quickReply.getCreatedAt())
                .build();
    }
}

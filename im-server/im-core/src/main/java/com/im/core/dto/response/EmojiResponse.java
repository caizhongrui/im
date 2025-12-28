package com.im.core.dto.response;

import com.im.domain.entity.Emoji;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 表情响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmojiResponse {

    /**
     * 表情ID
     */
    private Long id;

    /**
     * 表情名称
     */
    private String name;

    /**
     * 表情URL
     */
    private String url;

    /**
     * 分类
     */
    private String category;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 从实体转换
     */
    public static EmojiResponse fromEntity(Emoji emoji) {
        return EmojiResponse.builder()
                .id(emoji.getId())
                .name(emoji.getName())
                .url(emoji.getUrl())
                .category(emoji.getCategory())
                .sortOrder(emoji.getSortOrder())
                .build();
    }
}

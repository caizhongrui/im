package com.im.core.dto.response;

import com.im.domain.entity.CodeSnippet;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 代码片段响应
 */
@Data
@Builder
public class CodeSnippetResponse {

    private Long id;
    private Long messageId;
    private String language;
    private String code;
    private String title;
    private String fileName;
    private LocalDateTime createdAt;

    /**
     * 从实体转换
     */
    public static CodeSnippetResponse fromEntity(CodeSnippet snippet) {
        if (snippet == null) {
            return null;
        }
        return CodeSnippetResponse.builder()
                .id(snippet.getId())
                .messageId(snippet.getMessageId())
                .language(snippet.getLanguage())
                .code(snippet.getCode())
                .title(snippet.getTitle())
                .fileName(snippet.getFileName())
                .createdAt(snippet.getCreatedAt())
                .build();
    }
}

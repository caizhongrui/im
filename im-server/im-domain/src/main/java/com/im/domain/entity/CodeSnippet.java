package com.im.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.im.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 代码片段实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("im_code_snippet")
public class CodeSnippet extends BaseEntity {

    /**
     * 关联消息ID
     */
    private Long messageId;

    /**
     * 编程语言
     */
    private String language;

    /**
     * 代码内容
     */
    private String code;

    /**
     * 标题
     */
    private String title;

    /**
     * 文件名（可选）
     */
    private String fileName;

    // 支持的语言列表
    public static final String[] SUPPORTED_LANGUAGES = {
            "java", "javascript", "typescript", "python", "go", "rust",
            "c", "cpp", "csharp", "php", "ruby", "swift", "kotlin",
            "sql", "shell", "bash", "powershell",
            "html", "css", "scss", "less",
            "json", "xml", "yaml", "toml", "markdown",
            "dockerfile", "nginx", "graphql"
    };

    /**
     * 检查语言是否支持
     */
    public static boolean isSupportedLanguage(String language) {
        if (language == null) return false;
        String lang = language.toLowerCase();
        for (String supported : SUPPORTED_LANGUAGES) {
            if (supported.equals(lang)) {
                return true;
            }
        }
        return true; // 允许任意语言，前端会处理高亮
    }
}

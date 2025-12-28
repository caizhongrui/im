package com.im.admin.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 文件统计响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileStatsResponse {

    /**
     * 文件总数
     */
    private Long totalFiles;

    /**
     * 总存储大小（字节）
     */
    private Long totalSize;

    /**
     * 今日上传数
     */
    private Long todayUploads;

    /**
     * 按类型统计
     */
    private Map<String, Long> byType;
}

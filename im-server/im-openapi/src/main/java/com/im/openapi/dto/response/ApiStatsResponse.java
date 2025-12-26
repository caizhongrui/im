package com.im.openapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * API 统计响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiStatsResponse {

    /**
     * 客户端 ID
     */
    private String clientId;

    /**
     * 统计周期
     */
    private String period;

    /**
     * 总调用次数
     */
    private Long totalCalls;

    /**
     * 成功调用次数
     */
    private Long successCalls;

    /**
     * 失败调用次数
     */
    private Long failedCalls;

    /**
     * 平均响应时间（毫秒）
     */
    private Double avgResponseTime;

    /**
     * 错误率（百分比）
     */
    private Double errorRate;

    /**
     * 按 API 路径的调用统计
     */
    private Map<String, Long> callsByPath;

    /**
     * 按响应码的统计
     */
    private Map<Integer, Long> callsByResponseCode;

    /**
     * 统计开始时间
     */
    private LocalDateTime startTime;

    /**
     * 统计结束时间
     */
    private LocalDateTime endTime;
}

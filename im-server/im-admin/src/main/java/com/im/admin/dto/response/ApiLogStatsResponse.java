package com.im.admin.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * API 日志统计响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiLogStatsResponse {

    /**
     * 今日调用次数
     */
    private Long todayCalls;

    /**
     * 本月调用次数
     */
    private Long monthCalls;

    /**
     * 总调用次数
     */
    private Long totalCalls;

    /**
     * 平均响应时间（ms）
     */
    private Double avgResponseTime;

    /**
     * 错误率（%）
     */
    private Double errorRate;

    /**
     * API 调用排行
     */
    private List<ApiRank> topApis;

    /**
     * 客户端调用排行
     */
    private List<ClientRank> topClients;

    /**
     * 调用趋势
     */
    private List<TrendItem> callsTrend;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApiRank {
        private String apiPath;
        private String method;
        private Long count;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClientRank {
        private String clientId;
        private String clientName;
        private Long count;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrendItem {
        private String date;
        private Long count;
    }
}

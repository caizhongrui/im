package com.im.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.im.admin.dto.request.ApiLogQueryRequest;
import com.im.admin.dto.response.ApiLogStatsResponse;
import com.im.openapi.entity.ApiCallLog;

/**
 * 管理员 API 日志服务
 */
public interface AdminApiLogService {

    /**
     * 分页查询 API 调用日志
     */
    IPage<ApiCallLog> queryLogs(ApiLogQueryRequest request);

    /**
     * 获取 API 统计信息
     */
    ApiLogStatsResponse getStats();

    /**
     * 获取 API 调用排行
     */
    ApiLogStatsResponse.ApiRank[] getTopApis(int limit);

    /**
     * 获取客户端调用排行
     */
    ApiLogStatsResponse.ClientRank[] getTopClients(int limit);
}

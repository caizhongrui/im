package com.im.openapi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.openapi.entity.ApiCallLog;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * API 调用日志 Mapper
 */
@Mapper
public interface ApiCallLogMapper extends BaseMapper<ApiCallLog> {

    /**
     * 统计客户端今日调用次数
     */
    @Select("SELECT COUNT(*) FROM im_api_call_log WHERE client_id = #{clientId} " +
            "AND created_at >= CURDATE()")
    long countTodayByClient(@Param("clientId") String clientId);

    /**
     * 统计客户端本月调用次数
     */
    @Select("SELECT COUNT(*) FROM im_api_call_log WHERE client_id = #{clientId} " +
            "AND created_at >= DATE_FORMAT(NOW(), '%Y-%m-01')")
    long countMonthByClient(@Param("clientId") String clientId);

    /**
     * 统计客户端在时间范围内的调用次数
     */
    @Select("SELECT COUNT(*) FROM im_api_call_log WHERE client_id = #{clientId} " +
            "AND created_at BETWEEN #{startTime} AND #{endTime}")
    long countByClientAndTimeRange(@Param("clientId") String clientId,
                                   @Param("startTime") LocalDateTime startTime,
                                   @Param("endTime") LocalDateTime endTime);

    /**
     * 查询客户端的调用日志（分页）
     */
    @Select("SELECT * FROM im_api_call_log WHERE client_id = #{clientId} " +
            "ORDER BY created_at DESC LIMIT #{limit} OFFSET #{offset}")
    List<ApiCallLog> findByClientId(@Param("clientId") String clientId,
                                    @Param("offset") int offset,
                                    @Param("limit") int limit);

    /**
     * 删除指定时间之前的日志
     */
    @Delete("DELETE FROM im_api_call_log WHERE created_at < #{before}")
    int deleteOlderThan(@Param("before") LocalDateTime before);

    /**
     * 统计平均响应时间
     */
    @Select("SELECT AVG(response_time) FROM im_api_call_log WHERE client_id = #{clientId} " +
            "AND created_at >= #{startTime}")
    Double avgResponseTime(@Param("clientId") String clientId, @Param("startTime") LocalDateTime startTime);

    /**
     * 统计错误率
     */
    @Select("SELECT COUNT(*) * 100.0 / NULLIF((SELECT COUNT(*) FROM im_api_call_log " +
            "WHERE client_id = #{clientId} AND created_at >= #{startTime}), 0) " +
            "FROM im_api_call_log WHERE client_id = #{clientId} " +
            "AND created_at >= #{startTime} AND response_code >= 400")
    Double errorRate(@Param("clientId") String clientId, @Param("startTime") LocalDateTime startTime);
}

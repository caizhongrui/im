package com.im.openapi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.openapi.entity.ApiQuota;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * API 配额 Mapper
 */
@Mapper
public interface ApiQuotaMapper extends BaseMapper<ApiQuota> {

    /**
     * 查询客户端的配额
     */
    @Select("SELECT * FROM im_api_quota WHERE client_id = #{clientId} AND quota_type = #{quotaType}")
    ApiQuota findByClientAndType(@Param("clientId") String clientId, @Param("quotaType") String quotaType);

    /**
     * 查询客户端的所有配额
     */
    @Select("SELECT * FROM im_api_quota WHERE client_id = #{clientId}")
    List<ApiQuota> findByClientId(@Param("clientId") String clientId);

    /**
     * 增加调用计数
     */
    @Update("UPDATE im_api_quota SET current_calls = current_calls + 1 " +
            "WHERE client_id = #{clientId} AND quota_type = #{quotaType}")
    int incrementCalls(@Param("clientId") String clientId, @Param("quotaType") String quotaType);

    /**
     * 重置配额
     */
    @Update("UPDATE im_api_quota SET current_calls = 0, reset_time = #{resetTime} " +
            "WHERE client_id = #{clientId} AND quota_type = #{quotaType}")
    int resetQuota(@Param("clientId") String clientId, @Param("quotaType") String quotaType,
                   @Param("resetTime") java.time.LocalDateTime resetTime);

    /**
     * 重置所有需要重置的配额
     */
    @Update("UPDATE im_api_quota SET current_calls = 0, " +
            "reset_time = CASE " +
            "  WHEN quota_type = 'DAILY' THEN DATE_ADD(reset_time, INTERVAL 1 DAY) " +
            "  WHEN quota_type = 'MONTHLY' THEN DATE_ADD(reset_time, INTERVAL 1 MONTH) " +
            "  WHEN quota_type = 'MINUTE' THEN DATE_ADD(reset_time, INTERVAL 1 MINUTE) " +
            "  ELSE reset_time END " +
            "WHERE reset_time < NOW()")
    int resetExpiredQuotas();
}

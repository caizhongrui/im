package com.im.openapi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.openapi.entity.WebhookConfig;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * Webhook 配置 Mapper
 */
@Mapper
public interface WebhookConfigMapper extends BaseMapper<WebhookConfig> {

    /**
     * 查询客户端的 Webhook 配置
     */
    @Select("SELECT * FROM im_webhook_config WHERE client_id = #{clientId}")
    List<WebhookConfig> findByClientId(@Param("clientId") String clientId);

    /**
     * 查询订阅了某事件的启用的 Webhook
     */
    @Select("SELECT * FROM im_webhook_config WHERE enabled = true " +
            "AND JSON_CONTAINS(events, JSON_QUOTE(#{event}))")
    List<WebhookConfig> findByEvent(@Param("event") String event);

    /**
     * 删除客户端的所有 Webhook 配置
     */
    @Delete("DELETE FROM im_webhook_config WHERE client_id = #{clientId}")
    int deleteByClientId(@Param("clientId") String clientId);
}

package com.im.admin.service;

import com.im.admin.dto.request.SystemConfigRequest;
import com.im.admin.entity.SystemConfig;

import java.util.List;
import java.util.Map;

/**
 * 系统配置服务接口
 */
public interface SystemConfigService {

    /**
     * 获取所有配置
     */
    List<SystemConfig> getAllConfigs();

    /**
     * 获取分组配置
     */
    List<SystemConfig> getConfigsByGroup(String group);

    /**
     * 获取单个配置
     */
    SystemConfig getConfig(String key);

    /**
     * 获取配置值
     */
    String getConfigValue(String key);

    /**
     * 获取配置值（带默认值）
     */
    String getConfigValue(String key, String defaultValue);

    /**
     * 获取整数配置值
     */
    Integer getIntValue(String key, Integer defaultValue);

    /**
     * 获取布尔配置值
     */
    Boolean getBooleanValue(String key, Boolean defaultValue);

    /**
     * 设置配置
     */
    void setConfig(SystemConfigRequest request);

    /**
     * 批量设置配置
     */
    void batchSetConfigs(List<SystemConfigRequest> requests);

    /**
     * 删除配置
     */
    void deleteConfig(String key);

    /**
     * 获取所有配置分组
     */
    List<String> getConfigGroups();

    /**
     * 刷新配置缓存
     */
    void refreshCache();
}

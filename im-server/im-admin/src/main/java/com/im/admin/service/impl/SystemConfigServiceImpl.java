package com.im.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.im.admin.dto.request.SystemConfigRequest;
import com.im.admin.entity.SystemConfig;
import com.im.admin.mapper.SystemConfigMapper;
import com.im.admin.service.SystemConfigService;
import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 系统配置服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SystemConfigServiceImpl implements SystemConfigService {

    private final SystemConfigMapper systemConfigMapper;
    private final StringRedisTemplate redisTemplate;

    private static final String CONFIG_CACHE_KEY = "im:config:";
    private final Map<String, String> localCache = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        refreshCache();
    }

    @Override
    public List<SystemConfig> getAllConfigs() {
        return systemConfigMapper.selectList(null);
    }

    @Override
    public List<SystemConfig> getConfigsByGroup(String group) {
        return systemConfigMapper.selectByGroup(group);
    }

    @Override
    public SystemConfig getConfig(String key) {
        return systemConfigMapper.selectByKey(key);
    }

    @Override
    public String getConfigValue(String key) {
        return getConfigValue(key, null);
    }

    @Override
    public String getConfigValue(String key, String defaultValue) {
        // 先从本地缓存获取
        String value = localCache.get(key);
        if (value != null) {
            return value;
        }

        // 从 Redis 获取
        value = redisTemplate.opsForValue().get(CONFIG_CACHE_KEY + key);
        if (value != null) {
            localCache.put(key, value);
            return value;
        }

        // 从数据库获取
        SystemConfig config = systemConfigMapper.selectByKey(key);
        if (config != null) {
            value = config.getConfigValue();
            // 更新缓存
            redisTemplate.opsForValue().set(CONFIG_CACHE_KEY + key, value);
            localCache.put(key, value);
            return value;
        }

        return defaultValue;
    }

    @Override
    public Integer getIntValue(String key, Integer defaultValue) {
        String value = getConfigValue(key, null);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    @Override
    public Boolean getBooleanValue(String key, Boolean defaultValue) {
        String value = getConfigValue(key, null);
        if (value == null) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }

    @Override
    @Transactional
    public void setConfig(SystemConfigRequest request) {
        SystemConfig config = systemConfigMapper.selectByKey(request.getKey());

        if (config == null) {
            // 新增
            config = new SystemConfig();
            config.setConfigKey(request.getKey());
            config.setConfigValue(request.getValue());
            config.setValueType(request.getValueType());
            config.setConfigGroup(request.getGroup());
            config.setDescription(request.getDescription());
            config.setIsSystem(false);
            systemConfigMapper.insert(config);
        } else {
            // 更新
            config.setConfigValue(request.getValue());
            if (request.getValueType() != null) {
                config.setValueType(request.getValueType());
            }
            if (request.getGroup() != null) {
                config.setConfigGroup(request.getGroup());
            }
            if (request.getDescription() != null) {
                config.setDescription(request.getDescription());
            }
            systemConfigMapper.updateById(config);
        }

        // 更新缓存
        redisTemplate.opsForValue().set(CONFIG_CACHE_KEY + request.getKey(), request.getValue());
        localCache.put(request.getKey(), request.getValue());

        log.info("设置系统配置: key={}, value={}", request.getKey(), request.getValue());
    }

    @Override
    @Transactional
    public void batchSetConfigs(List<SystemConfigRequest> requests) {
        for (SystemConfigRequest request : requests) {
            setConfig(request);
        }
    }

    @Override
    @Transactional
    public void deleteConfig(String key) {
        SystemConfig config = systemConfigMapper.selectByKey(key);
        if (config == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "配置不存在");
        }

        if (Boolean.TRUE.equals(config.getIsSystem())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "系统配置不可删除");
        }

        systemConfigMapper.deleteById(config.getId());

        // 删除缓存
        redisTemplate.delete(CONFIG_CACHE_KEY + key);
        localCache.remove(key);

        log.info("删除系统配置: key={}", key);
    }

    @Override
    public List<String> getConfigGroups() {
        List<SystemConfig> configs = systemConfigMapper.selectList(null);
        return configs.stream()
                .map(SystemConfig::getConfigGroup)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public void refreshCache() {
        log.info("刷新系统配置缓存...");

        localCache.clear();

        List<SystemConfig> configs = systemConfigMapper.selectList(null);
        for (SystemConfig config : configs) {
            String key = config.getConfigKey();
            String value = config.getConfigValue();
            redisTemplate.opsForValue().set(CONFIG_CACHE_KEY + key, value);
            localCache.put(key, value);
        }

        log.info("系统配置缓存刷新完成，共 {} 条配置", configs.size());
    }
}

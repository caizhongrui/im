package com.im.openapi.service.impl;

import com.im.openapi.entity.ApiQuota;
import com.im.openapi.mapper.ApiQuotaMapper;
import com.im.openapi.service.RateLimitService;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 限流服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RateLimitServiceImpl implements RateLimitService {

    private final ApiQuotaMapper quotaMapper;

    // 内存中的令牌桶缓存（用于分钟级限流）
    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    // 默认每分钟请求限制
    private static final int DEFAULT_REQUESTS_PER_MINUTE = 60;

    // 默认每日请求限制
    private static final long DEFAULT_DAILY_LIMIT = 10000;

    // 默认每月请求限制
    private static final long DEFAULT_MONTHLY_LIMIT = 300000;

    @Override
    public boolean isAllowed(String clientId) {
        // 使用令牌桶算法进行分钟级限流
        Bucket bucket = buckets.computeIfAbsent(clientId, this::createBucket);
        return bucket.tryConsume(1);
    }

    @Override
    @Transactional
    public boolean tryAcquire(String clientId, String quotaType) {
        ApiQuota quota = quotaMapper.findByClientAndType(clientId, quotaType);
        if (quota == null) {
            return true; // 没有配置配额则放行
        }

        // 检查是否需要重置
        if (quota.needsReset()) {
            resetQuota(clientId, quotaType);
            quota = quotaMapper.findByClientAndType(clientId, quotaType);
        }

        // 检查是否超额
        if (quota.isExceeded()) {
            log.warn("客户端配额已用完: clientId={}, quotaType={}, current={}, max={}",
                    clientId, quotaType, quota.getCurrentCalls(), quota.getMaxCalls());
            return false;
        }

        // 增加计数
        quotaMapper.incrementCalls(clientId, quotaType);
        return true;
    }

    @Override
    public long getRemainingQuota(String clientId, String quotaType) {
        ApiQuota quota = quotaMapper.findByClientAndType(clientId, quotaType);
        if (quota == null) {
            return Long.MAX_VALUE;
        }
        return Math.max(0, quota.getMaxCalls() - quota.getCurrentCalls());
    }

    @Override
    public List<ApiQuota> getClientQuotas(String clientId) {
        return quotaMapper.findByClientId(clientId);
    }

    @Override
    @Transactional
    public void initClientQuotas(String clientId) {
        LocalDateTime now = LocalDateTime.now();

        // 创建每日配额
        ApiQuota dailyQuota = new ApiQuota();
        dailyQuota.setClientId(clientId);
        dailyQuota.setQuotaType(ApiQuota.TYPE_DAILY);
        dailyQuota.setMaxCalls(DEFAULT_DAILY_LIMIT);
        dailyQuota.setCurrentCalls(0L);
        dailyQuota.setResetTime(now.plusDays(1).withHour(0).withMinute(0).withSecond(0));
        dailyQuota.setCreatedAt(now);
        quotaMapper.insert(dailyQuota);

        // 创建每月配额
        ApiQuota monthlyQuota = new ApiQuota();
        monthlyQuota.setClientId(clientId);
        monthlyQuota.setQuotaType(ApiQuota.TYPE_MONTHLY);
        monthlyQuota.setMaxCalls(DEFAULT_MONTHLY_LIMIT);
        monthlyQuota.setCurrentCalls(0L);
        monthlyQuota.setResetTime(now.with(TemporalAdjusters.firstDayOfNextMonth())
                .withHour(0).withMinute(0).withSecond(0));
        monthlyQuota.setCreatedAt(now);
        quotaMapper.insert(monthlyQuota);

        log.info("初始化客户端配额: clientId={}", clientId);
    }

    @Override
    @Transactional
    public void updateQuotaLimit(String clientId, String quotaType, long maxCalls) {
        ApiQuota quota = quotaMapper.findByClientAndType(clientId, quotaType);
        if (quota != null) {
            quota.setMaxCalls(maxCalls);
            quotaMapper.updateById(quota);
            log.info("更新配额限制: clientId={}, quotaType={}, maxCalls={}", clientId, quotaType, maxCalls);
        }
    }

    @Override
    @Transactional
    public void resetQuota(String clientId, String quotaType) {
        ApiQuota quota = quotaMapper.findByClientAndType(clientId, quotaType);
        if (quota == null) {
            return;
        }

        LocalDateTime newResetTime;
        switch (quotaType) {
            case ApiQuota.TYPE_DAILY:
                newResetTime = LocalDateTime.now().plusDays(1).withHour(0).withMinute(0).withSecond(0);
                break;
            case ApiQuota.TYPE_MONTHLY:
                newResetTime = LocalDateTime.now().with(TemporalAdjusters.firstDayOfNextMonth())
                        .withHour(0).withMinute(0).withSecond(0);
                break;
            case ApiQuota.TYPE_MINUTE:
                newResetTime = LocalDateTime.now().plusMinutes(1);
                break;
            default:
                newResetTime = LocalDateTime.now().plusDays(1);
        }

        quotaMapper.resetQuota(clientId, quotaType, newResetTime);
        log.info("重置配额: clientId={}, quotaType={}", clientId, quotaType);
    }

    @Override
    @Transactional
    @Scheduled(fixedRate = 60000) // 每分钟执行一次
    public void resetExpiredQuotas() {
        int count = quotaMapper.resetExpiredQuotas();
        if (count > 0) {
            log.info("重置过期配额数量: {}", count);
        }
    }

    /**
     * 创建令牌桶
     */
    private Bucket createBucket(String clientId) {
        Bandwidth limit = Bandwidth.classic(
                DEFAULT_REQUESTS_PER_MINUTE,
                Refill.greedy(DEFAULT_REQUESTS_PER_MINUTE, Duration.ofMinutes(1))
        );
        return Bucket.builder().addLimit(limit).build();
    }
}

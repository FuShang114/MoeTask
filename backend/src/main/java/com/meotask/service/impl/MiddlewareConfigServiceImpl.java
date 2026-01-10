package com.meotask.service.impl;

import com.meotask.mapper.MiddlewareConfigMapper;
import com.meotask.model.MiddlewareConfig;
import com.meotask.service.MiddlewareConfigService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 中间件配置服务实现：
 * - L1：进程内 ConcurrentHashMap
 * - L2：Redis Hash（key = middleware:configs）
 * - DB：middleware_configs 表
 *
 * 读取流程：
 *   L1 -> Redis -> DB
 *
 * 刷新：
 *   启动时全量加载；之后每 5 秒检查一次 DB 的 MAX(updated_at)，如变化则自动刷新本地和 Redis。
 */
@Service
@RequiredArgsConstructor
public class MiddlewareConfigServiceImpl implements MiddlewareConfigService {

    private static final Logger log = LoggerFactory.getLogger(MiddlewareConfigServiceImpl.class);
    private static final String REDIS_KEY = "middleware:configs";

    private final MiddlewareConfigMapper configMapper;
    private final StringRedisTemplate redisTemplate;

    // L1 缓存
    private final Map<String, String> localCache = new ConcurrentHashMap<>();
    // 记录 DB 最新更新时间，用于定时检测变更
    private volatile LocalDateTime lastDbUpdatedAt;

    @PostConstruct
    public void init() {
        refreshAllFromDb();
    }

    @Override
    public String getConfigValue(String configKey) {
        if (configKey == null) {
            return null;
        }
        // 1. L1
        String val = localCache.get(configKey);
        if (val != null) {
            return val;
        }

        // 2. L2 Redis
        try {
            HashOperations<String, String, String> ops = redisTemplate.opsForHash();
            val = ops.get(REDIS_KEY, configKey);
            if (val != null) {
                localCache.put(configKey, val);
                return val;
            }
        } catch (Exception e) {
            log.warn("从 Redis 读取中间件配置失败，将回退到 DB：{}", e.getMessage());
        }

        // 3. DB
        MiddlewareConfig cfg = configMapper.selectByConfigKey(configKey);
        if (cfg != null) {
            val = cfg.getConfigValue();
            localCache.put(configKey, val);
            try {
                redisTemplate.opsForHash().put(REDIS_KEY, configKey, val);
            } catch (Exception e) {
                log.warn("写入 Redis 中间件配置失败：{}", e.getMessage());
            }
            return val;
        }

        return null;
    }

    @Override
    public Map<String, String> getAllConfigs() {
        if (!localCache.isEmpty()) {
            return Collections.unmodifiableMap(localCache);
        }

        refreshAllFromDb();
        return Collections.unmodifiableMap(localCache);
    }

    /**
     * 定时任务：每 5 秒检查一次 DB 中的最新更新时间，如有变化则刷新缓存。
     */
    @Scheduled(fixedDelay = 5000)
    public void checkAndRefresh() {
        try {
            LocalDateTime dbMax = configMapper.selectMaxUpdatedAt();
            if (dbMax == null) {
                return;
            }
            if (lastDbUpdatedAt == null || dbMax.isAfter(lastDbUpdatedAt)) {
                log.info("检测到 middleware_configs 有更新，刷新缓存...");
                refreshAllFromDb();
            }
        } catch (Exception e) {
            log.warn("检查 middleware_configs 更新时间失败：{}", e.getMessage());
        }
    }

    private void refreshAllFromDb() {
        List<MiddlewareConfig> all = configMapper.selectList(null);
        Map<String, String> map = all.stream()
                .collect(Collectors.toMap(MiddlewareConfig::getConfigKey, MiddlewareConfig::getConfigValue));

        localCache.clear();
        localCache.putAll(map);

        try {
            HashOperations<String, String, String> ops = redisTemplate.opsForHash();
            redisTemplate.delete(REDIS_KEY);
            if (!map.isEmpty()) {
                ops.putAll(REDIS_KEY, map);
            }
        } catch (Exception e) {
            log.warn("刷新 Redis 中间件配置失败：{}", e.getMessage());
        }

        lastDbUpdatedAt = configMapper.selectMaxUpdatedAt();
        log.info("中间件配置已从 DB 刷新完成，条目数：{}", map.size());
    }
}






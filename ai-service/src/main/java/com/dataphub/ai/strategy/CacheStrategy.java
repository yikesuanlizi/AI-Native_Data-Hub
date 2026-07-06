package com.dataphub.ai.strategy;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class CacheStrategy {

    private final StringRedisTemplate redisTemplate;

    @Value("${datahub.ai.strategy.cache-ttl:3600}")
    private long cacheTtl;

    public String get(String cacheKey) {
        try {
            String value = redisTemplate.opsForValue().get("ai:cache:" + cacheKey);
            if (value != null) {
                log.debug("AI缓存命中: {}", cacheKey.substring(0, Math.min(20, cacheKey.length())));
            }
            return value;
        } catch (Exception e) {
            log.warn("缓存读取失败: {}", e.getMessage());
            return null;
        }
    }

    public void put(String cacheKey, String value) {
        try {
            redisTemplate.opsForValue().set("ai:cache:" + cacheKey, value, cacheTtl, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("缓存写入失败: {}", e.getMessage());
        }
    }

}

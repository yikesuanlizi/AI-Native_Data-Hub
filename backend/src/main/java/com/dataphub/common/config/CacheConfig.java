package com.dataphub.common.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * 缓存配置
 * <p>
 * Phase 7.3 性能优化：基于 Redis 的缓存体系，按业务场景区分 TTL。
 * <p>
 * 缓存场景：
 * <ul>
 *   <li>aiSkillCache：AI Skill 结果缓存（默认 1 小时）</li>
 *   <li>metadataCache：元数据缓存（默认 30 分钟）</li>
 *   <li>modelConfigCache：模型配置缓存（默认 10 分钟）</li>
 *   <li>userPermissionsCache：用户权限缓存（默认 15 分钟）</li>
 *   <li>datasourceCache：数据源信息缓存（默认 10 分钟）</li>
 * </ul>
 *
 * @author DataHub
 */
@Configuration
@EnableCaching
@ConfigurationProperties(prefix = "datahub.cache")
public class CacheConfig {

    /** 默认 TTL（分钟） */
    private long defaultTtlMinutes = 30;

    /** 各缓存命名空间 TTL（分钟） */
    private Map<String, Long> ttls = new HashMap<>();

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        Jackson2JsonRedisSerializer<Object> jsonSerializer =
                new Jackson2JsonRedisSerializer<>(Object.class);

        ObjectMapper om = new ObjectMapper();
        om.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        om.activateDefaultTyping(LaissezFaireSubTypeValidator.instance,
                ObjectMapper.DefaultTyping.NON_FINAL);
        jsonSerializer.setObjectMapper(om);

        // key 用 String 序列化
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);
        // value 用 JSON 序列化
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        template.afterPropertiesSet();
        return template;
    }

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory factory) {
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(defaultTtlMinutes))
                .disableCachingNullValues()
                .serializeKeysWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(
                                new GenericJackson2JsonRedisSerializer()));

        // 按缓存名定制 TTL
        Map<String, RedisCacheConfiguration> configMap = new HashMap<>();
        if (ttls != null) {
            ttls.forEach((name, minutes) -> {
                configMap.put(name, defaultConfig.entryTtl(Duration.ofMinutes(minutes)));
            });
        }

        return RedisCacheManager.builder(factory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(configMap)
                .transactionAware()
                .build();
    }

    public long getDefaultTtlMinutes() { return defaultTtlMinutes; }
    public void setDefaultTtlMinutes(long defaultTtlMinutes) { this.defaultTtlMinutes = defaultTtlMinutes; }
    public Map<String, Long> getTtls() { return ttls; }
    public void setTtls(Map<String, Long> ttls) { this.ttls = ttls; }

}

package com.epilogue.admin.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * 两级缓存配置：Redis（L2 分布式，默认）+ Caffeine（L1 本地，需显式指定）
 *
 * <p>业务缓存（configs/dicts/menus 等低频变更、多实例需一致的数据）默认走 {@link #redisCacheManager}
 * （标注 {@code @Primary}），保证某实例 {@code @CacheEvict} 后其他实例立即看到最新值，避免多实例脏读。
 * 极热、可容忍短暂不一致的数据可在注解上显式 {@code cacheManager="caffeineCacheManager"} 走本地 L1。</p>
 *
 * @author epilogue
 */
@Configuration
@EnableCaching
public class CacheConfig {

    /**
     * L2: Redis 分布式缓存（默认）— 业务缓存跨实例共享，evict 立即全局生效。
     * <p>使用 JSON 序列化（无需实体实现 Serializable）；TTL 30min。</p>
     */
    @Bean
    @Primary
    public CacheManager redisCacheManager(RedisConnectionFactory connectionFactory) {
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(30))
                .disableCachingNullValues()
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()));
        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(config)
                .build();
    }

    /**
     * L1: Caffeine 本地缓存 — 需在注解上显式 {@code cacheManager="caffeineCacheManager"} 才使用。
     */
    @Bean
    public CacheManager caffeineCacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager();
        manager.setCaffeine(Caffeine.newBuilder()
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .maximumSize(500)
                .recordStats());
        return manager;
    }
}

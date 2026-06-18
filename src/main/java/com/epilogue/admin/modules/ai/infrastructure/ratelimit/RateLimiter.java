package com.epilogue.admin.modules.ai.infrastructure.ratelimit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Redis 滑动窗口频率限制器
 *
 * @author epilogue
 */
@Component
public class RateLimiter {

    private static final Logger log = LoggerFactory.getLogger(RateLimiter.class);

    private static final String KEY_PREFIX = "ai:ratelimit:file:";

    private final RedisTemplate<String, String> redisTemplate;

    @Value("${ai.ratelimit.file-analysis.max-requests:5}")
    private int maxRequests;

    @Value("${ai.ratelimit.file-analysis.window-seconds:60}")
    private int windowSeconds;

    public RateLimiter(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 尝试获取许可
     * @param userId 用户 ID
     * @return true 表示允许，false 表示被限流
     */
    public boolean tryAcquire(String userId) {
        String key = KEY_PREFIX + userId;
        long now = System.currentTimeMillis();
        long windowStart = now - windowSeconds * 1000L;

        // 移除窗口外的旧记录
        redisTemplate.opsForZSet().removeRangeByScore(key, 0, windowStart);

        // 统计当前窗口内的请求数
        Long count = redisTemplate.opsForZSet().count(key, windowStart, now);
        if (count != null && count >= maxRequests) {
            log.warn("AI 文件分析限流: userId={}, count={}, max={}", userId, count, maxRequests);
            return false;
        }

        // 记录本次请求
        redisTemplate.opsForZSet().add(key, String.valueOf(now), now);
        redisTemplate.expire(key, Duration.ofSeconds(windowSeconds + 10));
        return true;
    }
}

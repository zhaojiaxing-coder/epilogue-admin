package com.epilogue.admin.modules.ai.infrastructure.ratelimit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Collections;

/**
 * Redis 滑动窗口频率限制器（Lua 脚本保证原子性）
 *
 * @author epilogue
 */
@Component
public class RateLimiter {

    private static final Logger log = LoggerFactory.getLogger(RateLimiter.class);

    private static final String KEY_PREFIX = "ai:ratelimit:file:";

    // Lua 脚本：原子性地清理过期记录、检查窗口内数量、添加新记录
    private static final String SLIDING_WINDOW_SCRIPT = """
            local key = KEYS[1]
            local now = tonumber(ARGV[1])
            local windowStart = tonumber(ARGV[2])
            local maxRequests = tonumber(ARGV[3])
            local windowSeconds = tonumber(ARGV[4])
            
            -- 移除窗口外的旧记录
            redis.call('ZREMRANGEBYSCORE', key, 0, windowStart)
            
            -- 统计当前窗口内的请求数
            local count = redis.call('ZCOUNT', key, windowStart, now)
            
            if count >= maxRequests then
                return 0
            end
            
            -- 记录本次请求
            redis.call('ZADD', key, now, now)
            redis.call('EXPIRE', key, windowSeconds + 10)
            
            return 1
            """;

    private final RedisTemplate<String, String> redisTemplate;
    private final RedisScript<Long> slidingWindowScript;

    @Value("${ai.ratelimit.file-analysis.max-requests:5}")
    private int maxRequests;

    @Value("${ai.ratelimit.file-analysis.window-seconds:60}")
    private int windowSeconds;

    public RateLimiter(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.slidingWindowScript = RedisScript.of(SLIDING_WINDOW_SCRIPT, Long.class);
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

        try {
            Long result = redisTemplate.execute(
                    slidingWindowScript,
                    Collections.singletonList(key),
                    String.valueOf(now),
                    String.valueOf(windowStart),
                    String.valueOf(maxRequests),
                    String.valueOf(windowSeconds)
            );

            boolean allowed = result != null && result == 1;
            if (!allowed) {
                log.warn("AI 文件分析限流: userId={}, max={}", userId, maxRequests);
            }
            return allowed;
        } catch (Exception e) {
            log.error("限流器 Redis 执行失败，默认放行: userId={}", userId, e);
            // 限流器故障时默认放行，避免阻塞正常业务
            return true;
        }
    }
}

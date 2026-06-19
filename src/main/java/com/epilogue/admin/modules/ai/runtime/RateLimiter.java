package com.epilogue.admin.modules.ai.runtime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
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

    private static final String KEY_PREFIX = "ai:ratelimit:";
    private static final String FILE_ANALYSIS_SCOPE = "file-analysis";
    private static final String QUERY_SCOPE = "query";

    private static final String SLIDING_WINDOW_SCRIPT_PATH = "lua/sliding-window-rate-limit.lua";

    private final RedisTemplate<String, String> redisTemplate;
    private final RedisScript<Long> slidingWindowScript;

    @Value("${ai.ratelimit.file-analysis.max-requests:5}")
    private int maxRequests = 5;

    @Value("${ai.ratelimit.file-analysis.window-seconds:60}")
    private int windowSeconds = 60;

    @Value("${ai.ratelimit.query.max-requests:20}")
    private int queryMaxRequests = 20;

    @Value("${ai.ratelimit.query.window-seconds:60}")
    private int queryWindowSeconds = 60;

    public RateLimiter(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setScriptSource(new ResourceScriptSource(new ClassPathResource(SLIDING_WINDOW_SCRIPT_PATH)));
        script.setResultType(Long.class);
        this.slidingWindowScript = script;
    }

    /**
     * 尝试获取许可
     * @param userId 用户 ID
     * @return true 表示允许，false 表示被限流
     */
    public boolean tryAcquire(String userId) {
        return tryAcquire(FILE_ANALYSIS_SCOPE, userId, maxRequests, windowSeconds);
    }

    /**
     * 尝试获取 AI 查询许可。
     *
     * @param userId 用户 ID
     * @return true 表示允许，false 表示被限流
     */
    public boolean tryAcquireQuery(String userId) {
        return tryAcquire(QUERY_SCOPE, userId, queryMaxRequests, queryWindowSeconds);
    }

    private boolean tryAcquire(String scope, String userId, int maxRequests, int windowSeconds) {
        String key = KEY_PREFIX + scope + ":" + userId;
        long now = System.currentTimeMillis();
        long windowStart = now - windowSeconds * 1000L;
        String requestId = now + ":" + java.util.UUID.randomUUID();

        try {
            Long result = redisTemplate.execute(
                    slidingWindowScript,
                    Collections.singletonList(key),
                    String.valueOf(now),
                    String.valueOf(windowStart),
                    String.valueOf(maxRequests),
                    String.valueOf(windowSeconds),
                    requestId
            );

            boolean allowed = result != null && result == 1;
            if (!allowed) {
                log.warn("AI 请求限流: scope={}, userId={}, max={}", scope, userId, maxRequests);
            }
            return allowed;
        } catch (Exception e) {
            log.error("限流器 Redis 执行失败，默认放行: scope={}, userId={}", scope, userId, e);
            // 限流器故障时默认放行，避免阻塞正常业务
            return true;
        }
    }
}

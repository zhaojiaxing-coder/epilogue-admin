package com.epilogue.admin.common.security;

import com.epilogue.admin.common.foundation.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 登录安全服务 — 基于 Redis 的登录失败次数限制
 *
 * @author epilogue
 */
@Service
public class LoginAttemptService {

    private static final String LOGIN_FAIL_KEY_PREFIX = Constants.LOGIN_FAIL_KEY;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Value("${login.max-fail-count:5}")
    private int maxFailCount;

    @Value("${login.lock-minutes:15}")
    private int lockMinutes;

    /**
     * 检查 IP 是否已被锁定
     */
    public boolean isLocked(String ip) {
        String key = LOGIN_FAIL_KEY_PREFIX + ip;
        Integer count = (Integer) redisTemplate.opsForValue().get(key);
        return count != null && count >= maxFailCount;
    }

    /**
     * 记录一次登录失败
     */
    public void recordFailure(String ip) {
        String key = LOGIN_FAIL_KEY_PREFIX + ip;
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1) {
            redisTemplate.expire(key, lockMinutes, TimeUnit.MINUTES);
        }
    }

    /**
     * 登录成功后清除失败记录
     */
    public void clearAttempts(String ip) {
        String key = LOGIN_FAIL_KEY_PREFIX + ip;
        redisTemplate.delete(key);
    }
}

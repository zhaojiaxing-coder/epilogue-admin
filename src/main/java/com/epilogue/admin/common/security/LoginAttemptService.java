package com.epilogue.admin.common.security;

import com.epilogue.admin.common.foundation.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 登录安全服务 — 基于 Redis 的登录失败次数限制。
 *
 * <p>使用 {@link StringRedisTemplate} 做计数：值即数字字符串，读写序列化一致，
 * 避免与 Jackson typing 的 RedisTemplate 混用导致 ClassCastException。
 * 每次 {@code increment} 后确保 key 存在 TTL，杜绝「首次设置 TTL 失败 → 永久锁定」。</p>
 *
 * @author epilogue
 */
@Service
public class LoginAttemptService {

    private static final String LOGIN_FAIL_KEY_PREFIX = Constants.LOGIN_FAIL_KEY;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Value("${login.max-fail-count:5}")
    private int maxFailCount;

    @Value("${login.lock-minutes:15}")
    private int lockMinutes;

    /**
     * 检查 IP 是否已被锁定
     */
    public boolean isLocked(String ip) {
        String key = LOGIN_FAIL_KEY_PREFIX + ip;
        String value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            return false;
        }
        try {
            return Integer.parseInt(value) >= maxFailCount;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * 记录一次登录失败。
     * <p>每次都校验 TTL：只要计数存在却没有过期时间（首次设置失败或进程崩溃遗留），
     * 立即补设，避免该 IP 达到阈值后永久锁定无法自动解锁。</p>
     */
    public void recordFailure(String ip) {
        String key = LOGIN_FAIL_KEY_PREFIX + ip;
        Long count = redisTemplate.opsForValue().increment(key);
        Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
        // ttl == -1 表示 key 存在但无过期时间；count==1 为首次；两种情况都需设置 TTL
        if ((count != null && count == 1) || (ttl != null && ttl == -1)) {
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

package com.epilogue.admin.security.service;

import cn.hutool.core.util.IdUtil;
import com.epilogue.admin.common.constant.Constants;
import com.epilogue.admin.context.auth.domain.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Token 管理服务（Redis 版）。
 * 使用 Redis 存储 Token，支持 TTL 自动过期。
 *
 * @author epilogue
 */
@Service
public class TokenService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 为用户创建 Token 并存入 Redis
     */
    public String createTokenFromUser(User user) {
        String token = IdUtil.fastSimpleUUID();
        String key = Constants.LOGIN_TOKEN_KEY + token;
        redisTemplate.opsForValue().set(key, user, Constants.TOKEN_EXPIRE_MINUTES, TimeUnit.MINUTES);
        return token;
    }

    /**
     * 根据 Token 从 Redis 获取用户
     */
    public Optional<User> validateToken(String token) {
        String key = Constants.LOGIN_TOKEN_KEY + token;
        User user = (User) redisTemplate.opsForValue().get(key);
        return Optional.ofNullable(user);
    }

    /**
     * 刷新 Token 有效期
     */
    public void refreshToken(String token) {
        String key = Constants.LOGIN_TOKEN_KEY + token;
        redisTemplate.expire(key, Constants.TOKEN_EXPIRE_MINUTES, TimeUnit.MINUTES);
    }

    /**
     * 移除 Token（登出）
     */
    public void removeToken(String token) {
        String key = Constants.LOGIN_TOKEN_KEY + token;
        redisTemplate.delete(key);
    }

    /**
     * 从 Authorization 请求头中提取 Token
     */
    public String extractToken(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith(Constants.TOKEN_PREFIX)) {
            return authorizationHeader.substring(Constants.TOKEN_PREFIX.length());
        }
        return null;
    }
}
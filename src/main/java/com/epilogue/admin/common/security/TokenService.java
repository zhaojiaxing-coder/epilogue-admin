package com.epilogue.admin.common.security;

import cn.hutool.core.util.IdUtil;
import com.epilogue.admin.common.foundation.Constants;
import com.epilogue.admin.modules.auth.mapper.UserMapper;
import com.epilogue.admin.modules.auth.model.User;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Objects;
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

    private final RedisTemplate<String, Object> redisTemplate;
    private final UserMapper userMapper;

    public TokenService(RedisTemplate<String, Object> redisTemplate, UserMapper userMapper) {
        this.redisTemplate = Objects.requireNonNull(redisTemplate, "RedisTemplate must not be null");
        this.userMapper = Objects.requireNonNull(userMapper, "UserMapper must not be null");
    }

    /**
     * 为用户创建 Token 并存入 Redis
     *
     * @param user 用户信息（不可为 null）
     * @return 生成的 Token
     * @throws IllegalArgumentException 如果 user 为 null 或 id 为空
     */
    public String createTokenFromUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        if (user.getId() == null) {
            throw new IllegalArgumentException("User id cannot be null");
        }
        String token = IdUtil.fastSimpleUUID();
        String key = Constants.LOGIN_TOKEN_KEY + token;
        redisTemplate.opsForValue().set(key, user, Constants.TOKEN_EXPIRE_MINUTES, TimeUnit.MINUTES);
        return token;
    }

    /**
     * 根据 Token 从 Redis 获取用户
     */
    public Optional<User> validateToken(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        String key = Constants.LOGIN_TOKEN_KEY + token;
        User cachedUser = (User) redisTemplate.opsForValue().get(key);
        if (cachedUser == null || cachedUser.getId() == null) {
            return Optional.empty();
        }
        User currentUser = userMapper.selectById(cachedUser.getId());
        if (currentUser == null || !currentUser.isActive()
                || !Objects.equals(currentUser.getPassword(), cachedUser.getPassword())) {
            redisTemplate.delete(key);
            return Optional.empty();
        }
        return Optional.of(currentUser);
    }

    /**
     * 刷新 Token 有效期
     */
    public void refreshToken(String token) {
        if (token == null || token.isBlank()) {
            return;
        }
        String key = Constants.LOGIN_TOKEN_KEY + token;
        redisTemplate.expire(key, Constants.TOKEN_EXPIRE_MINUTES, TimeUnit.MINUTES);
    }

    /**
     * 移除 Token（登出）
     */
    public void removeToken(String token) {
        if (token == null || token.isBlank()) {
            return;
        }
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

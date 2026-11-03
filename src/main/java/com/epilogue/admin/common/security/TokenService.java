package com.epilogue.admin.common.security;

import com.epilogue.admin.common.foundation.Constants;
import com.epilogue.admin.modules.auth.mapper.UserMapper;
import com.epilogue.admin.modules.auth.model.User;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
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

    /** 用户 -> 令牌集合 的 key 前缀，与 {@link Constants#LOGIN_TOKEN_KEY} 配套使用。 */
    private static final String USER_TOKENS_KEY = Constants.USER_TOKENS_KEY;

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
        // 使用 UUID.randomUUID()（底层 SecureRandom，密码学安全），避免会话令牌被预测
        String token = UUID.randomUUID().toString().replace("-", "");
        String key = Constants.LOGIN_TOKEN_KEY + token;
        redisTemplate.opsForValue().set(key, user, Constants.TOKEN_EXPIRE_MINUTES, TimeUnit.MINUTES);
        // 额外登记"用户 -> 令牌集合"，改密/重置密码时才能把该用户的全部会话一次性踢掉。
        redisTemplate.opsForSet().add(USER_TOKENS_KEY + user.getId(), token);
        // 集合与令牌同寿命：后续每次鉴权都会给集合续期（见 validateToken），
        // 否则集合先过期、令牌还在，改密时就会漏踢活跃会话。
        redisTemplate.expire(USER_TOKENS_KEY + user.getId(), Constants.TOKEN_EXPIRE_MINUTES, TimeUnit.MINUTES);
        return token;
    }

    /**
     * 清空指定用户的全部登录会话。
     *
     * <p>改密、重置密码后必须调用，否则旧令牌在 TTL 到期前仍然有效——
     * 密码被泄露后"改密码"并不能把攻击者挤下线。</p>
     *
     * @param userId 用户 ID
     */
    public void removeAllTokensForUser(Long userId) {
        if (userId == null) {
            return;
        }
        String setKey = USER_TOKENS_KEY + userId;
        Set<Object> tokens = redisTemplate.opsForSet().members(setKey);
        if (tokens != null) {
            for (Object token : tokens) {
                if (token != null) {
                    redisTemplate.delete(Constants.LOGIN_TOKEN_KEY + token);
                }
            }
        }
        redisTemplate.delete(setKey);
    }

    /**
     * 根据 Token 从 Redis 获取用户。
     *
     * <p>以数据库中的当前用户为准（Redis 仅作会话存在性凭证）：校验用户仍存在且处于启用状态。
     * 注意：不比对密码——因为 {@link User#getPassword()} 标注了 {@code @JsonIgnore}，
     * 存入 Redis 时会被剔除，取回恒为 null，比对必然失败。改密后使旧会话失效由
     * {@link #removeAllTokensForUser(Long)} 负责，改密/重置密码的业务代码里已显式调用。</p>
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
        if (currentUser == null || !currentUser.isActive()) {
            redisTemplate.delete(key);
            return Optional.empty();
        }
        // 与令牌同步续期"用户 -> 令牌集合"，保证改密时能覆盖长时间活跃的会话。
        redisTemplate.expire(USER_TOKENS_KEY + currentUser.getId(),
                Constants.TOKEN_EXPIRE_MINUTES, TimeUnit.MINUTES);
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

package com.epilogue.admin.modules.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.epilogue.admin.modules.auth.mapper.UserMapper;
import com.epilogue.admin.modules.auth.model.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 认证领域服务 — 处理登录认证的核心业务逻辑
 *
 * @author epilogue
 */
@Service
public class AuthenticationService {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    /**
     * 构造时用注入的 encoder 真实生成一个哑 BCrypt 哈希。用户不存在时对其执行一次比对，
     * 抹平「用户存在 vs 不存在」的响应时间差，防止基于时序的用户名枚举。
     */
    private final String dummyHash;

    public AuthenticationService(UserMapper userMapper, BCryptPasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.dummyHash = passwordEncoder.encode("__timing_safe_dummy__");
    }

    /**
     * 用户登录认证
     *
     * @param username 用户名
     * @param rawPassword 明文密码
     * @return 认证成功返回用户，失败返回空
     */
    public Optional<User> authenticate(String username, String rawPassword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(wrapper);
        if (user == null) {
            // 执行一次哑校验以消除时序侧信道，避免用户名枚举
            passwordEncoder.matches(rawPassword, dummyHash);
            return Optional.empty();
        }
        if (!user.isActive()) {
            return Optional.empty();
        }
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            return Optional.empty();
        }
        return Optional.of(user);
    }

    /**
     * 加密密码
     */
    public String encodePassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }
}

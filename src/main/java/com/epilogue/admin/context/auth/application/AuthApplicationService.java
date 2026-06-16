package com.epilogue.admin.context.auth.application;

import ch.qos.logback.classic.Logger;
import com.epilogue.admin.common.constant.Constants;
import com.epilogue.admin.context.auth.domain.event.UserLoggedInEvent;
import com.epilogue.admin.context.auth.domain.model.Token;
import com.epilogue.admin.context.auth.domain.model.User;
import com.epilogue.admin.context.auth.domain.model.UserId;
import com.epilogue.admin.context.auth.domain.repository.UserRepository;
import com.epilogue.admin.context.auth.domain.service.AuthenticationService;
import com.epilogue.admin.context.auth.application.command.LoginCommand;
import com.epilogue.admin.context.auth.application.query.UserProfileQuery;
import com.epilogue.admin.shared.infrastructure.event.DomainEventPublisher;
import com.epilogue.admin.security.service.LoginAttemptService;
import com.epilogue.admin.security.service.TokenService;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 认证应用服务 — 编排登录/登出，薄层不做业务判断
 *
 * @author epilogue
 */
@Service
public class AuthApplicationService {

    private static final Logger log = (Logger) LoggerFactory.getLogger(AuthApplicationService.class);

    private final AuthenticationService authenticationService;
    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final LoginAttemptService loginAttemptService;
    private final DomainEventPublisher eventPublisher;

    public AuthApplicationService(
            AuthenticationService authenticationService,
            UserRepository userRepository,
            TokenService tokenService,
            LoginAttemptService loginAttemptService,
            DomainEventPublisher eventPublisher) {
        this.authenticationService = authenticationService;
        this.userRepository = userRepository;
        this.tokenService = tokenService;
        this.loginAttemptService = loginAttemptService;
        this.eventPublisher = eventPublisher;
    }

    /**
     * 用户登录 — 命令（写）
     */
    @Transactional
    public LoginResult login(LoginCommand command, String clientIp) {
        // 检查登录限流
        if (loginAttemptService.isLocked(clientIp)) {
            throw new IllegalStateException("登录失败次数过多，请15分钟后再试");
        }

        // 领域认证
        Optional<User> userOpt = authenticationService.authenticate(command.getUsername(), command.getPassword());
        if (userOpt.isEmpty()) {
            loginAttemptService.recordFailure(clientIp);
            log.warn("登录失败：username={}, ip={}", command.getUsername(), clientIp);
            throw new IllegalArgumentException("用户名或密码错误");
        }

        User user = userOpt.get();
        loginAttemptService.clearAttempts(clientIp);

        // 生成 Token（基础设施）
        String tokenValue = tokenService.createTokenFromUser(user);
        Token token = new Token(tokenValue);

        // 发布领域事件（发件箱模式：先写事件表，异步发 RocketMQ）
        UserLoggedInEvent event = new UserLoggedInEvent(
                user.getId().getValue(), user.getUsername(), clientIp);
        user.registerEvent(event);
        eventPublisher.publish(user.pullDomainEvents());

        return new LoginResult(tokenValue, new UserProfileQuery(user));
    }

    /**
     * 用户登出 — 从 Authorization 头提取 Token 并移除
     */
    public void logout(String authHeader) {
        String tokenValue = tokenService.extractToken(authHeader);
        if (tokenValue != null) {
            tokenService.removeToken(tokenValue);
        }
    }

    /**
     * 查询当前用户信息 — CQRS 读侧
     */
    public UserProfileQuery getCurrentUser(UserId userId) {
        return userRepository.findById(userId)
                .map(UserProfileQuery::new)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
    }

    /**
     * Token 校验与续期 — 供拦截器使用
     */
    public Optional<User> validateToken(String tokenValue) {
        return tokenService.validateToken(tokenValue);
    }

    public void refreshToken(String tokenValue) {
        tokenService.refreshToken(tokenValue);
    }

    // 登录结果
    public record LoginResult(String token, UserProfileQuery userInfo) {
    }
}
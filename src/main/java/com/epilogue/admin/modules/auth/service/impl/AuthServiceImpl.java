package com.epilogue.admin.modules.auth.service.impl;

import com.epilogue.admin.modules.auth.service.*;

import com.epilogue.admin.common.foundation.Constants;
import com.epilogue.admin.common.foundation.Messages;
import com.epilogue.admin.modules.auth.dto.LoginRequest;
import com.epilogue.admin.modules.auth.dto.UserProfileResponse;
import com.epilogue.admin.modules.auth.event.UserLoggedInEvent;
import com.epilogue.admin.modules.auth.mapper.UserMapper;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.modules.auth.service.AuthService;
import com.epilogue.admin.modules.auth.service.AuthenticationService;
import com.epilogue.admin.modules.notification.model.Notification;
import com.epilogue.admin.modules.notification.service.NotificationService;
import com.epilogue.admin.common.security.LoginAttemptService;
import com.epilogue.admin.common.security.TokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Optional;

/**
 * 认证服务实现
 *
 * @author epilogue
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final AuthenticationService authenticationService;
    private final UserMapper userMapper;
    private final TokenService tokenService;
    private final LoginAttemptService loginAttemptService;
    private final RabbitTemplate rabbitTemplate;
    private final NotificationService notificationService;

    public AuthServiceImpl(
            AuthenticationService authenticationService,
            UserMapper userMapper,
            TokenService tokenService,
            LoginAttemptService loginAttemptService,
            RabbitTemplate rabbitTemplate,
            NotificationService notificationService) {
        this.authenticationService = authenticationService;
        this.userMapper = userMapper;
        this.tokenService = tokenService;
        this.loginAttemptService = loginAttemptService;
        this.rabbitTemplate = rabbitTemplate;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public LoginResult login(LoginRequest request, String clientIp) {
        if (loginAttemptService.isLocked(clientIp)) {
            throw new IllegalStateException(Messages.LOGIN_LOCKED);
        }

        Optional<User> userOpt = authenticationService.authenticate(request.getUsername(), request.getPassword());
        if (userOpt.isEmpty()) {
            loginAttemptService.recordFailure(clientIp);
            log.warn("登录失败：username={}, ip={}", request.getUsername(), clientIp);
            throw new IllegalArgumentException(Messages.BAD_CREDENTIALS);
        }

        User user = userOpt.get();
        loginAttemptService.clearAttempts(clientIp);

        String tokenValue = tokenService.createTokenFromUser(user);

        UserLoggedInEvent event = new UserLoggedInEvent(
                user.getId(), user.getUsername(), clientIp);

        // 注册事务同步：在事务提交后再发送 MQ 事件和站内通知。
        // 说明：login 内的 token/限流均为 Redis 操作，不参与 DB 事务回滚；
        // 此处 @Transactional 的作用仅是提供 afterCommit 挂载点，确保副作用在主流程成功后触发。
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                publishLoginEvent(event);
                pushLoginNotification(user);
            }
        });

        return new LoginResult(tokenValue, new UserProfileResponse(user));
    }

    /** 发送登录事件（失败不影响登录主流程，独立捕获）。 */
    private void publishLoginEvent(UserLoggedInEvent event) {
        try {
            rabbitTemplate.convertAndSend(Constants.LOGIN_EVENT_EXCHANGE, "", event);
            log.info("登录事件已发送: userId={}, username={}", event.getUserId(), event.getUsername());
        } catch (Exception e) {
            log.warn("发送登录事件失败: userId={}", event.getUserId(), e);
        }
    }

    /** 推送登录站内通知（失败不影响登录主流程，独立捕获，避免与 MQ 发送互相连累）。 */
    private void pushLoginNotification(User user) {
        try {
            Notification notification = Notification.create(
                    Messages.LOGIN_SUCCESS,
                    "欢迎回来，" + user.getNickname() + "！",
                    "INFO",
                    null,
                    user.getId()
            );
            notificationService.createAndPush(notification);
        } catch (Exception e) {
            log.warn("推送登录通知失败: userId={}", user.getId(), e);
        }
    }

    @Override
    public void logout(String authHeader) {
        String tokenValue = tokenService.extractToken(authHeader);
        if (tokenValue != null) {
            tokenService.removeToken(tokenValue);
        }
    }

    @Override
    public UserProfileResponse getCurrentUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException(Messages.USER_NOT_FOUND);
        }
        return new UserProfileResponse(user);
    }

    @Override
    public Optional<User> validateToken(String tokenValue) {
        return tokenService.validateToken(tokenValue);
    }

    @Override
    public void refreshToken(String tokenValue) {
        tokenService.refreshToken(tokenValue);
    }
}

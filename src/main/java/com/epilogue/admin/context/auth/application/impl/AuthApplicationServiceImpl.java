package com.epilogue.admin.context.auth.application.impl;

import com.epilogue.admin.context.auth.application.AuthApplicationService;
import com.epilogue.admin.context.auth.application.command.LoginCommand;
import com.epilogue.admin.context.auth.application.query.UserProfileQuery;
import com.epilogue.admin.context.auth.domain.event.UserLoggedInEvent;
import com.epilogue.admin.context.auth.domain.model.Token;
import com.epilogue.admin.context.auth.domain.model.User;
import com.epilogue.admin.context.auth.domain.repository.UserRepository;
import com.epilogue.admin.context.auth.domain.service.AuthenticationService;
import com.epilogue.admin.context.notification.application.NotificationApplicationService;
import com.epilogue.admin.context.notification.domain.model.Notification;
import com.epilogue.admin.security.service.LoginAttemptService;
import com.epilogue.admin.security.service.TokenService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Optional;

/**
 * 认证应用服务实现
 *
 * @author epilogue
 */
@Slf4j
@Service
public class AuthApplicationServiceImpl implements AuthApplicationService {

    private static final String LOGIN_EVENT_EXCHANGE = "auth.user.logged_in";

    private final AuthenticationService authenticationService;
    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final LoginAttemptService loginAttemptService;
    private final ObjectProvider<RabbitTemplate> rabbitTemplateProvider;
    private final ObjectProvider<NotificationApplicationService> notificationServiceProvider;

    public AuthApplicationServiceImpl(
            AuthenticationService authenticationService,
            UserRepository userRepository,
            TokenService tokenService,
            LoginAttemptService loginAttemptService,
            ObjectProvider<RabbitTemplate> rabbitTemplateProvider,
            ObjectProvider<NotificationApplicationService> notificationServiceProvider) {
        this.authenticationService = authenticationService;
        this.userRepository = userRepository;
        this.tokenService = tokenService;
        this.loginAttemptService = loginAttemptService;
        this.rabbitTemplateProvider = rabbitTemplateProvider;
        this.notificationServiceProvider = notificationServiceProvider;
    }

    @Override
    @Transactional
    public LoginResult login(LoginCommand command, String clientIp) {
        if (loginAttemptService.isLocked(clientIp)) {
            throw new IllegalStateException("登录失败次数过多，请15分钟后再试");
        }

        Optional<User> userOpt = authenticationService.authenticate(command.getUsername(), command.getPassword());
        if (userOpt.isEmpty()) {
            loginAttemptService.recordFailure(clientIp);
            log.warn("登录失败：username={}, ip={}", command.getUsername(), clientIp);
            throw new IllegalArgumentException("用户名或密码错误");
        }

        User user = userOpt.get();
        loginAttemptService.clearAttempts(clientIp);

        String tokenValue = tokenService.createTokenFromUser(user);

        UserLoggedInEvent event = new UserLoggedInEvent(
                user.getId(), user.getUsername(), clientIp);

        // 事务提交后发送 RabbitMQ 消息和通知，保证一致性
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    RabbitTemplate rabbitTemplate = rabbitTemplateProvider.getIfAvailable();
                    if (rabbitTemplate != null) {
                        rabbitTemplate.convertAndSend(LOGIN_EVENT_EXCHANGE, "", event);
                        log.info("登录事件已发送: userId={}, username={}", event.getUserId(), event.getUsername());
                    }

                    NotificationApplicationService notificationService = notificationServiceProvider.getIfAvailable();
                    if (notificationService != null) {
                        Notification notification = Notification.create(
                                "登录成功",
                                "欢迎回来，" + user.getNickname() + "！",
                                "INFO",
                                null,
                                user.getId()
                        );
                        notificationService.createAndPush(notification);
                    }
                } catch (Exception e) {
                    log.warn("发送登录事件/通知失败: userId={}", event.getUserId(), e);
                }
            }
        });

        return new LoginResult(tokenValue, new UserProfileQuery(user));
    }

    @Override
    public void logout(String authHeader) {
        String tokenValue = tokenService.extractToken(authHeader);
        if (tokenValue != null) {
            tokenService.removeToken(tokenValue);
        }
    }

    @Override
    public UserProfileQuery getCurrentUser(Long userId) {
        return userRepository.findById(userId)
                .map(UserProfileQuery::new)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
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

package com.epilogue.admin.modules.auth.service.impl;

import com.epilogue.admin.common.constant.Constants;
import com.epilogue.admin.common.constant.Messages;
import com.epilogue.admin.modules.auth.dto.LoginDTO;
import com.epilogue.admin.modules.auth.dto.UserProfileDTO;
import com.epilogue.admin.modules.auth.event.UserLoggedInEvent;
import com.epilogue.admin.modules.auth.mapper.UserMapper;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.modules.auth.service.AuthService;
import com.epilogue.admin.modules.auth.service.AuthenticationService;
import com.epilogue.admin.modules.notification.model.Notification;
import com.epilogue.admin.modules.notification.service.NotificationService;
import com.epilogue.admin.security.service.LoginAttemptService;
import com.epilogue.admin.security.service.TokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.ObjectProvider;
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
    private final ObjectProvider<RabbitTemplate> rabbitTemplateProvider;
    private final ObjectProvider<NotificationService> notificationServiceProvider;

    public AuthServiceImpl(
            AuthenticationService authenticationService,
            UserMapper userMapper,
            TokenService tokenService,
            LoginAttemptService loginAttemptService,
            ObjectProvider<RabbitTemplate> rabbitTemplateProvider,
            ObjectProvider<NotificationService> notificationServiceProvider) {
        this.authenticationService = authenticationService;
        this.userMapper = userMapper;
        this.tokenService = tokenService;
        this.loginAttemptService = loginAttemptService;
        this.rabbitTemplateProvider = rabbitTemplateProvider;
        this.notificationServiceProvider = notificationServiceProvider;
    }

    @Override
    @Transactional
    public LoginResult login(LoginDTO dto, String clientIp) {
        if (loginAttemptService.isLocked(clientIp)) {
            throw new IllegalStateException(Messages.LOGIN_LOCKED);
        }

        Optional<User> userOpt = authenticationService.authenticate(dto.getUsername(), dto.getPassword());
        if (userOpt.isEmpty()) {
            loginAttemptService.recordFailure(clientIp);
            log.warn("登录失败：username={}, ip={}", dto.getUsername(), clientIp);
            throw new IllegalArgumentException(Messages.BAD_CREDENTIALS);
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
                        rabbitTemplate.convertAndSend(Constants.LOGIN_EVENT_EXCHANGE, "", event);
                        log.info("登录事件已发送: userId={}, username={}", event.getUserId(), event.getUsername());
                    }

                    NotificationService notificationService = notificationServiceProvider.getIfAvailable();
                    if (notificationService != null) {
                        Notification notification = Notification.create(
                                Messages.LOGIN_SUCCESS,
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

        return new LoginResult(tokenValue, new UserProfileDTO(user));
    }

    @Override
    public void logout(String authHeader) {
        String tokenValue = tokenService.extractToken(authHeader);
        if (tokenValue != null) {
            tokenService.removeToken(tokenValue);
        }
    }

    @Override
    public UserProfileDTO getCurrentUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException(Messages.USER_NOT_FOUND);
        }
        return new UserProfileDTO(user);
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

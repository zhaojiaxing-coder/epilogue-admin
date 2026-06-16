package com.epilogue.admin.context.auth.application;

import com.epilogue.admin.context.auth.application.command.LoginCommand;
import com.epilogue.admin.context.auth.application.query.UserProfileQuery;
import com.epilogue.admin.context.auth.domain.model.User;

import java.util.Optional;

/**
 * 认证应用服务接口
 *
 * @author epilogue
 */
public interface AuthApplicationService {

    LoginResult login(LoginCommand command, String clientIp);

    void logout(String authHeader);

    UserProfileQuery getCurrentUser(Long userId);

    Optional<User> validateToken(String tokenValue);

    void refreshToken(String tokenValue);

    record LoginResult(String token, UserProfileQuery userInfo) {}
}

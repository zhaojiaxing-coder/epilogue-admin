package com.epilogue.admin.modules.auth.service;

import com.epilogue.admin.modules.auth.dto.LoginRequest;
import com.epilogue.admin.modules.auth.dto.UserProfileResponse;
import com.epilogue.admin.modules.auth.model.User;

import java.util.Optional;

/**
 * 认证服务接口
 *
 * @author epilogue
 */
public interface AuthService {

    LoginResult login(LoginRequest request, String clientIp);

    void logout(String authHeader);

    UserProfileResponse getCurrentUser(Long userId);

    Optional<User> validateToken(String tokenValue);

    void refreshToken(String tokenValue);

    record LoginResult(String token, UserProfileResponse userInfo) {}
}

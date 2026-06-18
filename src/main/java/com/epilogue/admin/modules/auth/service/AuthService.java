package com.epilogue.admin.modules.auth.service;

import com.epilogue.admin.modules.auth.dto.LoginDTO;
import com.epilogue.admin.modules.auth.dto.UserProfileDTO;
import com.epilogue.admin.modules.auth.model.User;

import java.util.Optional;

/**
 * 认证服务接口
 *
 * @author epilogue
 */
public interface AuthService {

    LoginResult login(LoginDTO dto, String clientIp);

    void logout(String authHeader);

    UserProfileDTO getCurrentUser(Long userId);

    Optional<User> validateToken(String tokenValue);

    void refreshToken(String tokenValue);

    record LoginResult(String token, UserProfileDTO userInfo) {}
}

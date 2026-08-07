package com.epilogue.admin.modules.auth.controller;

import com.epilogue.admin.common.log.OperationLog;
import com.epilogue.admin.common.log.BusinessType;
import com.epilogue.admin.common.foundation.Messages;
import com.epilogue.admin.common.foundation.ApiResponse;
import com.epilogue.admin.common.util.ServletUtils;
import com.epilogue.admin.modules.auth.dto.LoginRequest;
import com.epilogue.admin.modules.auth.dto.LoginResponse;
import com.epilogue.admin.modules.auth.dto.RegisterRequest;
import com.epilogue.admin.modules.auth.dto.ForgotPasswordRequest;
import com.epilogue.admin.modules.auth.dto.UserProfileResponse;
import com.epilogue.admin.modules.auth.service.AuthService;
import com.epilogue.admin.modules.auth.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录控制器
 *
 * @author epilogue
 */
@Tag(name = "登录管理", description = "用户登录相关接口")
@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @Operation(summary = "用户注册")
    @OperationLog(title = "登录管理", businessType = BusinessType.CREATE)
    @PostMapping("/register")
    public ApiResponse register(@Valid @RequestBody RegisterRequest request) {
        userService.register(request);
        return ApiResponse.success(Messages.REGISTER_SUCCESS);
    }

    @Operation(summary = "忘记密码（预留信息核验后重置）")
    @OperationLog(title = "登录管理", businessType = BusinessType.UPDATE)
    @PostMapping("/forgot-password")
    public ApiResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        userService.resetPasswordByVerification(request);
        return ApiResponse.success(Messages.PASSWORD_RESET_SUCCESS);
    }

    @Operation(summary = "用户登录")
    @OperationLog(title = "登录管理", businessType = BusinessType.LOGIN)
    @PostMapping("/login")
    public ApiResponse login(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request) {
        String clientIp = ServletUtils.getClientIp(request);
        AuthService.LoginResult result = authService.login(loginRequest, clientIp);
        return ApiResponse.success(toLoginResponse(result));
    }

    @Operation(summary = "用户登出")
    @OperationLog(title = "登录管理", businessType = BusinessType.LOGOUT)
    @PostMapping("/logout")
    public ApiResponse logout(HttpServletRequest request) {
        authService.logout(request.getHeader("Authorization"));
        return ApiResponse.success(Messages.LOGOUT_SUCCESS);
    }

    private LoginResponse toLoginResponse(AuthService.LoginResult result) {
        UserProfileResponse profile = result.userInfo();
        LoginResponse.UserInfo userInfo = LoginResponse.UserInfo.builder()
                .id(profile.getId())
                .username(profile.getUsername())
                .nickname(profile.getNickname())
                .avatar(profile.getAvatar())
                .email(profile.getEmail())
                .phone(profile.getPhone())
                .role(profile.getRole())
                .createTime(profile.getCreateTime())
                .build();
        return LoginResponse.builder()
                .token(result.token())
                .userInfo(userInfo)
                .build();
    }
}

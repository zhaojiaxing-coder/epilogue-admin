package com.epilogue.admin.modules.auth.controller;

import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.constant.BusinessType;
import com.epilogue.admin.common.constant.Messages;
import com.epilogue.admin.common.core.domain.ApiResponse;
import com.epilogue.admin.common.utils.ServletUtils;
import com.epilogue.admin.modules.auth.dto.LoginDTO;
import com.epilogue.admin.modules.auth.dto.LoginUserVo;
import com.epilogue.admin.modules.auth.dto.UserProfileDTO;
import com.epilogue.admin.modules.auth.service.AuthService;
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

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "用户登录")
    @OperationLog(title = "登录管理", businessType = BusinessType.LOGIN)
    @PostMapping("/login")
    public ApiResponse login(@Valid @RequestBody LoginDTO dto, HttpServletRequest request) {
        String clientIp = ServletUtils.getClientIp(request);
        AuthService.LoginResult result = authService.login(dto, clientIp);
        return ApiResponse.success(toLoginUserVo(result));
    }

    @Operation(summary = "用户登出")
    @OperationLog(title = "登录管理", businessType = BusinessType.LOGOUT)
    @PostMapping("/logout")
    public ApiResponse logout(HttpServletRequest request) {
        authService.logout(request.getHeader("Authorization"));
        return ApiResponse.success(Messages.LOGOUT_SUCCESS);
    }

    private LoginUserVo toLoginUserVo(AuthService.LoginResult result) {
        UserProfileDTO profile = result.userInfo();
        LoginUserVo.UserInfoVo userInfo = LoginUserVo.UserInfoVo.builder()
                .id(profile.getId())
                .username(profile.getUsername())
                .nickname(profile.getNickname())
                .avatar(profile.getAvatar())
                .email(profile.getEmail())
                .phone(profile.getPhone())
                .role(profile.getRole())
                .createTime(profile.getCreateTime())
                .build();
        return LoginUserVo.builder()
                .token(result.token())
                .userInfo(userInfo)
                .build();
    }
}

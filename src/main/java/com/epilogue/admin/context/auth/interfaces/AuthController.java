package com.epilogue.admin.context.auth.interfaces;

import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.core.domain.AjaxResult;
import com.epilogue.admin.common.utils.ServletUtils;
import com.epilogue.admin.context.auth.application.AuthApplicationService;
import com.epilogue.admin.context.auth.application.command.LoginCommand;
import com.epilogue.admin.context.auth.application.query.UserProfileQuery;
import com.epilogue.admin.context.auth.interfaces.dto.LoginUserVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录控制器 — 极薄层，仅做 HTTP ↔ 应用层适配
 *
 * @author epilogue
 */
@Tag(name = "登录管理", description = "用户登录相关接口")
@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthApplicationService authApplicationService;

    public AuthController(AuthApplicationService authApplicationService) {
        this.authApplicationService = authApplicationService;
    }

    @Operation(summary = "用户登录")
    @OperationLog(title = "登录管理", businessType = "LOGIN")
    @PostMapping("/login")
    public AjaxResult login(@Valid @RequestBody LoginCommand command, HttpServletRequest request) {
        String clientIp = ServletUtils.getClientIp(request);
        try {
            AuthApplicationService.LoginResult result = authApplicationService.login(command, clientIp);
            return AjaxResult.success(toLoginUserVo(result));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    @Operation(summary = "用户登出")
    @OperationLog(title = "登录管理", businessType = "LOGOUT")
    @PostMapping("/logout")
    public AjaxResult logout(HttpServletRequest request) {
        authApplicationService.logout(request.getHeader("Authorization"));
        return AjaxResult.success("登出成功");
    }

    private LoginUserVo toLoginUserVo(AuthApplicationService.LoginResult result) {
        UserProfileQuery profile = result.userInfo();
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

package com.epilogue.admin.modules.auth.controller;

import com.epilogue.admin.common.foundation.ApiResponse;
import com.epilogue.admin.common.foundation.TableDataInfo;
import com.epilogue.admin.common.foundation.Messages;
import com.epilogue.admin.common.exception.ErrorCode;
import com.epilogue.admin.common.exception.ServiceException;
import com.epilogue.admin.common.util.SecurityUtils;
import com.epilogue.admin.common.foundation.CommonPageQuery;
import com.epilogue.admin.modules.auth.dto.LoginResponse;
import com.epilogue.admin.modules.auth.dto.PasswordRequest;
import com.epilogue.admin.modules.auth.dto.ProfileRequest;
import com.epilogue.admin.modules.auth.dto.UserRequest;
import com.epilogue.admin.modules.auth.dto.UserProfileResponse;
import com.epilogue.admin.modules.auth.service.AuthService;
import com.epilogue.admin.modules.auth.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户管理控制器
 *
 * @author epilogue
 */
@Tag(name = "用户管理", description = "用户信息相关接口")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final AuthService authService;
    private final UserService userService;

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/info")
    public ApiResponse getInfo() {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            throw new ServiceException(ErrorCode.UNAUTHORIZED);
        }
        UserProfileResponse profile = authService.getCurrentUser(userId);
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
        return ApiResponse.success(userInfo);
    }

    @Operation(summary = "用户分页列表")
    @GetMapping("/list")
    public ApiResponse list(@Valid CommonPageQuery query) {
        SecurityUtils.requireAdmin();
        TableDataInfo result = userService.listPage(query);
        return ApiResponse.success(result);
    }

    @Operation(summary = "新增用户")
    @PostMapping
    public ApiResponse add(@Valid @RequestBody UserRequest request) {
        SecurityUtils.requireAdmin();
        userService.add(request);
        return ApiResponse.success(Messages.CREATE_SUCCESS);
    }

    @Operation(summary = "编辑用户")
    @PutMapping("/{id}")
    public ApiResponse edit(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
        SecurityUtils.requireAdmin();
        userService.edit(id, request);
        return ApiResponse.success(Messages.UPDATE_SUCCESS);
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public ApiResponse delete(@PathVariable Long id) {
        SecurityUtils.requireAdmin();
        userService.delete(id);
        return ApiResponse.success(Messages.DELETE_SUCCESS);
    }

    @Operation(summary = "重置密码")
    @PutMapping("/{id}/reset-password")
    public ApiResponse resetPassword(@PathVariable Long id) {
        SecurityUtils.requireAdmin();
        userService.resetPassword(id);
        return ApiResponse.success(Messages.PASSWORD_RESET);
    }

    @Operation(summary = "切换用户状态")
    @PutMapping("/{id}/status")
    public ApiResponse toggleStatus(@PathVariable Long id) {
        SecurityUtils.requireAdmin();
        String msg = userService.toggleStatus(id);
        return ApiResponse.success(msg);
    }

    @Operation(summary = "修改当前用户个人信息")
    @PutMapping("/profile")
    public ApiResponse updateProfile(@Valid @RequestBody ProfileRequest request) {
        userService.updateProfile(request);
        return ApiResponse.success(Messages.UPDATE_SUCCESS);
    }

    @Operation(summary = "修改当前用户密码")
    @PutMapping("/password")
    public ApiResponse changePassword(@Valid @RequestBody PasswordRequest request) {
        userService.changePassword(request);
        return ApiResponse.success(Messages.PASSWORD_CHANGED);
    }
}

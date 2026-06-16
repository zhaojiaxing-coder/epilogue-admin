package com.epilogue.admin.controller.system;

import com.epilogue.admin.common.core.domain.AjaxResult;
import com.epilogue.admin.common.utils.SecurityUtils;
import com.epilogue.admin.context.auth.application.AuthApplicationService;
import com.epilogue.admin.context.auth.application.query.UserProfileQuery;
import com.epilogue.admin.context.auth.domain.model.UserId;
import com.epilogue.admin.vo.LoginUserVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户信息控制器
 *
 * @author epilogue
 */
@Tag(name = "用户管理", description = "用户信息相关接口")
@RestController
@RequestMapping("/api/user")
public class SysUserController {

    private final AuthApplicationService authApplicationService;

    public SysUserController(AuthApplicationService authApplicationService) {
        this.authApplicationService = authApplicationService;
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/info")
    public AjaxResult getInfo() {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return AjaxResult.error(401, "未登录");
        }
        UserProfileQuery profile = authApplicationService.getCurrentUser(UserId.of(userId));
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
        return AjaxResult.success(userInfo);
    }
}

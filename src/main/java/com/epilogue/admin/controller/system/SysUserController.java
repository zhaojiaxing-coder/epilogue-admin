package com.epilogue.admin.controller.system;

import com.epilogue.admin.common.core.domain.AjaxResult;
import com.epilogue.admin.common.utils.SecurityUtils;
import com.epilogue.admin.entity.SysUser;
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

    /**
     * 获取当前登录用户信息
     *
     * @return 用户信息
     */
    @Operation(summary = "获取当前用户信息")
    @GetMapping("/info")
    public AjaxResult getInfo() {
        SysUser user = SecurityUtils.getLoginUser();
        if (user == null) {
            return AjaxResult.error(401, "未登录");
        }

        LoginUserVo.UserInfoVo userInfo = LoginUserVo.UserInfoVo.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .createTime(user.getCreateTime() != null ? user.getCreateTime().toString() : "")
                .build();

        return AjaxResult.success(userInfo);
    }
}

package com.epilogue.admin.controller.system;

import com.epilogue.admin.common.constant.Constants;
import com.epilogue.admin.common.annotation.OperationLog;
import com.epilogue.admin.common.core.domain.AjaxResult;
import com.epilogue.admin.dto.LoginBody;
import com.epilogue.admin.entity.SysUser;
import com.epilogue.admin.security.service.TokenService;
import com.epilogue.admin.service.system.ISysUserService;
import com.epilogue.admin.vo.LoginUserVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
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
public class SysLoginController {

    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    private TokenService tokenService;

    /**
     * 用户登录
     *
     * @param loginBody 登录请求体 { username, password }
     * @return 登录结果，包含 Token 和用户信息
     */
    @Operation(summary = "用户登录")
    @OperationLog(title = "登录管理", businessType = "LOGIN")
    @PostMapping("/login")
    public AjaxResult login(@Valid @RequestBody LoginBody loginBody) {
        // 校验用户名密码
        SysUser user = sysUserService.login(loginBody.getUsername(), loginBody.getPassword());
        if (user == null) {
            return AjaxResult.error("用户名或密码错误");
        }

        // 生成 Token
        String token = tokenService.createToken(user);

        // 构建用户信息 VO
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

        // 构建登录响应
        LoginUserVo loginUserVo = LoginUserVo.builder()
                .token(token)
                .userInfo(userInfo)
                .build();

        return AjaxResult.success(loginUserVo);
    }

    /**
     * 用户登出
     *
     * @param request HTTP 请求，用于提取 Token
     * @return 登出结果
     */
    @Operation(summary = "用户登出")
    @OperationLog(title = "登录管理", businessType = "LOGOUT")
    @PostMapping("/logout")
    public AjaxResult logout(HttpServletRequest request) {
        String authHeader = request.getHeader(Constants.HEADER_AUTHORIZATION);
        String token = tokenService.extractToken(authHeader);
        if (token != null) {
            tokenService.removeToken(token);
        }
        return AjaxResult.success("登出成功");
    }
}

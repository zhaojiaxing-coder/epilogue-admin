package com.epilogue.admin.context.auth.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求体，前端发送: { username: "admin", password: "admin123" }
 *
 * @author epilogue
 */
@Data
public class LoginBody {

    // 用户名
    @NotBlank(message = "用户名不能为空")
    private String username;

    // 密码
    @NotBlank(message = "密码不能为空")
    private String password;
}

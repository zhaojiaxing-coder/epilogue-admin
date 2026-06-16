package com.epilogue.admin.context.auth.application.command;

import jakarta.validation.constraints.NotBlank;

/**
 * 登录命令
 *
 * @author epilogue
 */
public class LoginCommand {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    public LoginCommand() {
    }

    public LoginCommand(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
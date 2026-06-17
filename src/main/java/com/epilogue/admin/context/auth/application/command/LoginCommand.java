package com.epilogue.admin.context.auth.application.command;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 登录命令
 *
 * @author epilogue
 */
@Setter
@Getter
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

}
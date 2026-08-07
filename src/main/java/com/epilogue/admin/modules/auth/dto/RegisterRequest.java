package com.epilogue.admin.modules.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户自助注册请求。
 *
 * @author epilogue
 */
@Setter
@Getter
@Schema(description = "注册请求")
public class RegisterRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户名")
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度必须在 3 到 50 个字符之间")
    private String username;

    @Schema(description = "密码")
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 100, message = "密码长度必须在 6 到 100 个字符之间")
    private String password;

    @Schema(description = "昵称")
    @Size(max = 50, message = "昵称长度不能超过 50 个字符")
    private String nickname;

    @Schema(description = "手机号（用于找回密码身份核验）")
    @Size(max = 20, message = "手机号长度不能超过 20 个字符")
    private String phone;

    @Schema(description = "邮箱（用于找回密码身份核验）")
    @Size(max = 100, message = "邮箱长度不能超过 100 个字符")
    private String email;

    public RegisterRequest() {
    }
}

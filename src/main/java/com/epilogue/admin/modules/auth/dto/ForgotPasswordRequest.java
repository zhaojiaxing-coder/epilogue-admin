package com.epilogue.admin.modules.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

/**
 * 忘记密码请求（基于预留信息核验身份）。
 *
 * @author epilogue
 */
@Setter
@Getter
@Schema(description = "忘记密码请求")
public class ForgotPasswordRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户名")
    @NotBlank(message = "用户名不能为空")
    private String username;

    @Schema(description = "预留手机号或邮箱（与注册时一致方可重置）")
    @NotBlank(message = "预留手机号或邮箱不能为空")
    private String credential;

    @Schema(description = "新密码")
    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 100, message = "密码长度必须在 6 到 100 个字符之间")
    private String newPassword;

    public ForgotPasswordRequest() {
    }
}

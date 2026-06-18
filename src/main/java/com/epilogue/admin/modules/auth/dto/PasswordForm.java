package com.epilogue.admin.modules.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改密码表单
 *
 * @author epilogue
 */
@Data
@Schema(description = "修改密码表单")
public class PasswordForm {

    @Schema(description = "原密码")
    @NotBlank(message = "原密码不能为空")
    @Size(min = 6, max = 100, message = "原密码长度必须在 6 到 100 个字符之间")
    private String oldPassword;

    @Schema(description = "新密码")
    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 100, message = "新密码长度必须在 6 到 100 个字符之间")
    private String newPassword;

    // Explicit getters/setters
    public String getOldPassword() { return oldPassword; }
    public void setOldPassword(String oldPassword) { this.oldPassword = oldPassword; }

    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
}

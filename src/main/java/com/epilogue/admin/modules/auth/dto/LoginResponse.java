package com.epilogue.admin.modules.auth.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 登录响应，前端期望: { token: "xxx", userInfo: { id, username, ... } }
 *
 * @author epilogue
 */
@Data
@Builder
public class LoginResponse {

    // 登录 Token
    private String token;

    // 用户信息
    private UserInfo userInfo;

    // 用户信息
    @Data
    @Builder
    public static class UserInfo {

        // 用户 ID
        private Long id;

        // 用户名
        private String username;

        // 昵称
        private String nickname;

        // 头像 URL
        private String avatar;

        // 邮箱
        private String email;

        // 手机号
        private String phone;

        // 角色名称
        private String role;

        // 创建时间
        private String createTime;
    }
}

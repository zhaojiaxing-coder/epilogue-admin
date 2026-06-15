package com.epilogue.admin.vo;

import lombok.Builder;
import lombok.Data;

/**
 * 登录响应 VO，前端期望: { token: "xxx", userInfo: { id, username, ... } }
 *
 * @author epilogue
 */
@Data
@Builder
public class LoginUserVo {

    /** 登录 Token */
    private String token;

    /** 用户信息 */
    private UserInfoVo userInfo;

    /**
     * 用户信息 VO
     */
    @Data
    @Builder
    public static class UserInfoVo {

        /** 用户 ID */
        private Long id;

        /** 用户名 */
        private String username;

        /** 昵称 */
        private String nickname;

        /** 头像 URL */
        private String avatar;

        /** 邮箱 */
        private String email;

        /** 手机号 */
        private String phone;

        /** 角色名称 */
        private String role;

        /** 创建时间 */
        private String createTime;
    }
}

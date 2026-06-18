package com.epilogue.admin.modules.auth.dto;

/**
 * 登录响应 VO，前端期望: { token: "xxx", userInfo: { id, username, ... } }
 *
 * @author epilogue
 */
public class LoginUserVo {

    // 登录 Token
    private String token;

    // 用户信息
    private UserInfoVo userInfo;

    // 用户信息 VO
    public static class UserInfoVo {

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

        // Explicit builder for inner class
        public static UserInfoVoBuilder builder() {
            return new UserInfoVoBuilder();
        }

        public static class UserInfoVoBuilder {
            private Long id;
            private String username;
            private String nickname;
            private String avatar;
            private String email;
            private String phone;
            private String role;
            private String createTime;

            public UserInfoVoBuilder id(Long id) { this.id = id; return this; }
            public UserInfoVoBuilder username(String username) { this.username = username; return this; }
            public UserInfoVoBuilder nickname(String nickname) { this.nickname = nickname; return this; }
            public UserInfoVoBuilder avatar(String avatar) { this.avatar = avatar; return this; }
            public UserInfoVoBuilder email(String email) { this.email = email; return this; }
            public UserInfoVoBuilder phone(String phone) { this.phone = phone; return this; }
            public UserInfoVoBuilder role(String role) { this.role = role; return this; }
            public UserInfoVoBuilder createTime(String createTime) { this.createTime = createTime; return this; }

            public UserInfoVo build() {
                UserInfoVo vo = new UserInfoVo();
                vo.id = this.id;
                vo.username = this.username;
                vo.nickname = this.nickname;
                vo.avatar = this.avatar;
                vo.email = this.email;
                vo.phone = this.phone;
                vo.role = this.role;
                vo.createTime = this.createTime;
                return vo;
            }
        }

        // Explicit getters/setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getNickname() { return nickname; }
        public void setNickname(String nickname) { this.nickname = nickname; }

        public String getAvatar() { return avatar; }
        public void setAvatar(String avatar) { this.avatar = avatar; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }

        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }

        public String getCreateTime() { return createTime; }
        public void setCreateTime(String createTime) { this.createTime = createTime; }
    }

    // Explicit builder method for outer class
    public static LoginUserVoBuilder builder() {
        return new LoginUserVoBuilder();
    }

    public static class LoginUserVoBuilder {
        private String token;
        private UserInfoVo userInfo;

        public LoginUserVoBuilder token(String token) {
            this.token = token;
            return this;
        }

        public LoginUserVoBuilder userInfo(UserInfoVo userInfo) {
            this.userInfo = userInfo;
            return this;
        }

        public LoginUserVo build() {
            LoginUserVo vo = new LoginUserVo();
            vo.token = this.token;
            vo.userInfo = this.userInfo;
            return vo;
        }
    }

    // Explicit getters/setters
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public UserInfoVo getUserInfo() { return userInfo; }
    public void setUserInfo(UserInfoVo userInfo) { this.userInfo = userInfo; }
}

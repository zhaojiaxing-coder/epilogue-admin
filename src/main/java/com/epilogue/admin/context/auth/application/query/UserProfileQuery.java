package com.epilogue.admin.context.auth.application.query;

import com.epilogue.admin.context.auth.domain.model.User;

/**
 * 用户查询服务 — CQRS 读侧，直接查询不走领域模型
 *
 * @author epilogue
 */
public class UserProfileQuery {

    private final Long id;
    private final String username;
    private final String nickname;
    private final String avatar;
    private final String email;
    private final String phone;
    private final String role;
    private final String createTime;

    public UserProfileQuery(User user) {
        this.id = Long.valueOf(user.getId().getValue());
        this.username = user.getUsername();
        this.nickname = user.getNickname();
        this.avatar = user.getAvatar();
        this.email = user.getEmail();
        this.phone = user.getPhone();
        this.role = user.getRole();
        this.createTime = user.getCreateTime() != null ? user.getCreateTime().toString() : "";
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getNickname() { return nickname; }
    public String getAvatar() { return avatar; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getRole() { return role; }
    public String getCreateTime() { return createTime; }
}
package com.epilogue.admin.context.auth.domain.model;

import com.epilogue.admin.shared.domain.AggregateRoot;

import java.time.LocalDateTime;

/**
 * 用户聚合根 — 身份认证上下文的核心
 *
 * @author epilogue
 */
public class User extends AggregateRoot<UserId> {

    private UserId id;
    private String username;
    private String password;
    private String nickname;
    private String email;
    private String phone;
    private String avatar;
    private UserStatus status;
    private String role;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 供 Repository 重建使用
    public User() {
    }

    // 工厂方法：创建新用户
    public static User create(String username, String encodedPassword, String nickname) {
        User user = new User();
        user.username = username;
        user.password = encodedPassword;
        user.nickname = nickname;
        user.status = UserStatus.ACTIVE;
        user.createTime = LocalDateTime.now();
        user.updateTime = LocalDateTime.now();
        return user;
    }

    // 领域行为：修改密码
    public void changePassword(String newEncodedPassword) {
        this.password = newEncodedPassword;
        this.updateTime = LocalDateTime.now();
    }

    // 领域行为：更新个人信息
    public void updateProfile(String nickname, String email, String phone, String avatar) {
        this.nickname = nickname;
        this.email = email;
        this.phone = phone;
        this.avatar = avatar;
        this.updateTime = LocalDateTime.now();
    }

    // 领域行为：停用
    public void disable() {
        this.status = UserStatus.DISABLED;
        this.updateTime = LocalDateTime.now();
    }

    // 领域行为：启用
    public void enable() {
        this.status = UserStatus.ACTIVE;
        this.updateTime = LocalDateTime.now();
    }

    public boolean isActive() {
        return this.status == UserStatus.ACTIVE;
    }

    // Getters
    @Override
    public UserId getId() { return id; }
    public void setId(UserId id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    public UserStatus getStatus() { return status; }
    public void setStatus(UserStatus status) { this.status = status; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}

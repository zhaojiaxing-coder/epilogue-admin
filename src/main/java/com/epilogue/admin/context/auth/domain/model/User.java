package com.epilogue.admin.context.auth.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户领域模型
 *
 * @author epilogue
 */
@Getter
@Setter
public class User implements Serializable {

    private Long id;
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

    public User() {}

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

    public void changePassword(String newEncodedPassword) {
        this.password = newEncodedPassword;
        this.updateTime = LocalDateTime.now();
    }

    public void updateProfile(String nickname, String email, String phone, String avatar) {
        this.nickname = nickname;
        this.email = email;
        this.phone = phone;
        this.avatar = avatar;
        this.updateTime = LocalDateTime.now();
    }

    public void disable() {
        this.status = UserStatus.DISABLED;
        this.updateTime = LocalDateTime.now();
    }

    public void enable() {
        this.status = UserStatus.ACTIVE;
        this.updateTime = LocalDateTime.now();
    }

    public boolean isActive() {
        return this.status == UserStatus.ACTIVE;
    }

}

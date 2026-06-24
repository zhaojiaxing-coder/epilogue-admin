package com.epilogue.admin.modules.auth.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.epilogue.admin.common.foundation.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户数据模型，映射 sys_user 表。
 *
 * @author epilogue
 */
@Getter
@Setter
@TableName("sys_user")
public class User extends BaseEntity {

    private String username;
    @JsonIgnore
    private String password;
    private String nickname;
    private String email;
    private String phone;
    private String avatar;

    private String status;

    private String role;

    public User() {}

    public static User create(String username, String encodedPassword, String nickname) {
        User user = new User();
        user.username = username;
        user.password = encodedPassword;
        user.nickname = nickname;
        user.status = UserStatus.ACTIVE.getCode();
        return user;
    }

    public void changePassword(String newEncodedPassword) {
        this.password = newEncodedPassword;
    }

    public void updateProfile(String nickname, String email, String phone, String avatar) {
        this.nickname = nickname;
        this.email = email;
        this.phone = phone;
        this.avatar = avatar;
    }

    public void disable() {
        this.status = UserStatus.DISABLED.getCode();
    }

    public void enable() {
        this.status = UserStatus.ACTIVE.getCode();
    }

    public boolean isActive() {
        return UserStatus.ACTIVE.getCode().equals(this.status);
    }

}

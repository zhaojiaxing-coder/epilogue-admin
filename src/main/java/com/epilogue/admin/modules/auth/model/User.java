package com.epilogue.admin.modules.auth.model;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户数据模型，映射 sys_user 表。
 *
 * @author epilogue
 */
@Getter
@Setter
@TableName("sys_user")
public class User implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;
    @JsonIgnore
    private String password;
    private String nickname;
    private String email;
    private String phone;
    private String avatar;

    private String status;

    private String role;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "2")
    private String delFlag;

    public User() {}

    public static User create(String username, String encodedPassword, String nickname) {
        User user = new User();
        user.username = username;
        user.password = encodedPassword;
        user.nickname = nickname;
        user.status = UserStatus.ACTIVE.getCode();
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
        this.status = UserStatus.DISABLED.getCode();
        this.updateTime = LocalDateTime.now();
    }

    public void enable() {
        this.status = UserStatus.ACTIVE.getCode();
        this.updateTime = LocalDateTime.now();
    }

    public boolean isActive() {
        return UserStatus.ACTIVE.getCode().equals(this.status);
    }

}

package com.epilogue.admin.modules.auth.dto;

import com.epilogue.admin.modules.auth.model.User;
import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户资料响应。
 *
 * @author epilogue
 */
@Getter
public class UserProfileResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String username;
    private final String nickname;
    private final String avatar;
    private final String email;
    private final String phone;
    private final String role;
    private final String createTime;

    public UserProfileResponse(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.nickname = user.getNickname();
        this.avatar = user.getAvatar();
        this.email = user.getEmail();
        this.phone = user.getPhone();
        this.role = user.getRole();
        this.createTime = user.getCreateTime() != null ? user.getCreateTime().toString() : "";
    }

}

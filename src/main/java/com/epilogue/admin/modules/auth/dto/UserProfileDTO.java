package com.epilogue.admin.modules.auth.dto;

import com.epilogue.admin.modules.auth.model.User;
import lombok.Getter;

/**
 * 用户资料 DTO（原 UserProfileQuery）
 *
 * @author epilogue
 */
@Getter
public class UserProfileDTO {

    private final Long id;
    private final String username;
    private final String nickname;
    private final String avatar;
    private final String email;
    private final String phone;
    private final String role;
    private final String createTime;

    public UserProfileDTO(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.nickname = user.getNickname();
        this.avatar = user.getAvatar();
        this.email = user.getEmail();
        this.phone = user.getPhone();
        this.role = user.getRole();
        this.createTime = user.getCreateTime() != null ? user.getCreateTime().toString() : "";
    }

    // Explicit getters
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getNickname() { return nickname; }
    public String getAvatar() { return avatar; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getRole() { return role; }
    public String getCreateTime() { return createTime; }
}

package com.epilogue.admin.context.auth.application.query;

import com.epilogue.admin.context.auth.domain.model.User;
import lombok.Getter;

/**
 * 用户查询服务 — CQRS 读侧，直接查询不走领域模型
 *
 * @author epilogue
 */
@Getter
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
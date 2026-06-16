package com.epilogue.admin.context.auth.domain.event;

import java.io.Serializable;

/**
 * 用户登录成功事件
 *
 * @author epilogue
 */
public class UserLoggedInEvent implements Serializable {

    private final Long userId;
    private final String username;
    private final String ip;

    public UserLoggedInEvent(Long userId, String username, String ip) {
        this.userId = userId;
        this.username = username;
        this.ip = ip;
    }

    public String eventType() {
        return "auth.user.logged_in";
    }

    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getIp() { return ip; }
}

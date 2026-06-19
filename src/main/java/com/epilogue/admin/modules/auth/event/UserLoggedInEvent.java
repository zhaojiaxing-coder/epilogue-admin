package com.epilogue.admin.modules.auth.event;

import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户登录成功事件
 *
 * @author epilogue
 */
@Getter
public class UserLoggedInEvent implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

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

    // Explicit getters
    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getIp() { return ip; }
}

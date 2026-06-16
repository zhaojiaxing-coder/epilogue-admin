package com.epilogue.admin.context.auth.domain.event;

import com.epilogue.admin.shared.domain.DomainEvent;

/**
 * 用户登录成功事件
 *
 * @author epilogue
 */
public class UserLoggedInEvent extends DomainEvent {

    private final String userId;
    private final String username;
    private final String ip;

    public UserLoggedInEvent(String userId, String username, String ip) {
        super();
        this.userId = userId;
        this.username = username;
        this.ip = ip;
    }

    @Override
    public String eventType() {
        return "auth.user.logged_in";
    }

    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getIp() { return ip; }
}

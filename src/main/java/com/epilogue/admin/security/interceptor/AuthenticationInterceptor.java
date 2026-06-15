package com.epilogue.admin.security.interceptor;

import com.epilogue.admin.common.constant.Constants;
import com.epilogue.admin.entity.SysUser;
import com.epilogue.admin.security.context.AuthenticationContextHolder;
import com.epilogue.admin.security.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 认证拦截器，校验每个请求的 Bearer Token。
 * 校验通过后将用户信息存入 AuthenticationContextHolder。
 *
 * @author epilogue
 */
@Slf4j
@Component
public class AuthenticationInterceptor implements HandlerInterceptor {

    @Autowired
    private TokenService tokenService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String authHeader = request.getHeader(Constants.HEADER_AUTHORIZATION);
        String token = tokenService.extractToken(authHeader);

        if (token == null) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"未登录或 Token 已过期\"}");
            return false;
        }

        SysUser user = tokenService.getUserByToken(token);
        if (user == null) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"Token 无效或已过期\"}");
            return false;
        }

        // 将用户信息存入 ThreadLocal，供后续业务使用
        AuthenticationContextHolder.setContext(user);

        // 刷新 Token 有效期（若依标准做法：每次请求自动续期）
        tokenService.refreshToken(token);

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        // 请求结束后清除 ThreadLocal，防止内存泄漏
        AuthenticationContextHolder.clearContext();
    }
}

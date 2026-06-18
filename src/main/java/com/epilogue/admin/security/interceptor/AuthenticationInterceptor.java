package com.epilogue.admin.security.interceptor;

import com.epilogue.admin.common.constant.Constants;
import com.epilogue.admin.common.constant.Messages;
import com.epilogue.admin.common.core.domain.ApiResponse;
import com.epilogue.admin.common.exception.ErrorCode;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.security.context.AuthenticationContextHolder;
import com.epilogue.admin.security.service.TokenService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Optional;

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

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String authHeader = request.getHeader(Constants.HEADER_AUTHORIZATION);
        String token = tokenService.extractToken(authHeader);

        // SSE 不支持自定义 header，fallback 到 query param
        if (token == null) {
            token = request.getParameter("token");
        }

        if (token == null) {
            writeJsonResponse(response, 401, ApiResponse.error(ErrorCode.UNAUTHORIZED, Messages.UNAUTHORIZED));
            return false;
        }

        Optional<User> userOpt = tokenService.validateToken(token);
        if (userOpt.isEmpty()) {
            writeJsonResponse(response, 401, ApiResponse.error(ErrorCode.UNAUTHORIZED, Messages.TOKEN_INVALID));
            return false;
        }

        AuthenticationContextHolder.setContext(userOpt.get());
        tokenService.refreshToken(token);

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        AuthenticationContextHolder.clearContext();
    }

    private void writeJsonResponse(HttpServletResponse response, int status, ApiResponse result)
            throws Exception {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}

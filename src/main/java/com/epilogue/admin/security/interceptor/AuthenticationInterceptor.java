package com.epilogue.admin.security.interceptor;

import com.alibaba.ttl.TransmittableThreadLocal;
import com.epilogue.admin.common.constant.Constants;
import com.epilogue.admin.common.constant.Messages;
import com.epilogue.admin.common.core.ApiResponse;
import com.epilogue.admin.common.exception.ErrorCode;
import com.epilogue.admin.modules.auth.model.User;
import com.epilogue.admin.security.context.AuthenticationContextHolder;
import com.epilogue.admin.security.service.TokenService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Optional;

/**
 * 认证拦截器，校验每个请求的 Bearer Token。
 * 校验通过后将用户信息存入 AuthenticationContextHolder。
 * Token 刷新仅在请求成功时执行，避免无效刷新。
 * 使用 TransmittableThreadLocal 支持跨线程池传递 token。
 *
 * @author epilogue
 */
@Component
public class AuthenticationInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationInterceptor.class);

    private final TokenService tokenService;
    private final ObjectMapper objectMapper;

    // TransmittableThreadLocal 保存当前请求的 token，供 afterCompletion 刷新使用，支持跨线程池传递
    private static final TransmittableThreadLocal<String> TOKEN_HOLDER = new TransmittableThreadLocal<>();

    public AuthenticationInterceptor(TokenService tokenService, ObjectMapper objectMapper) {
        this.tokenService = tokenService;
        this.objectMapper = objectMapper;
    }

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
        // 保存 token 到 ThreadLocal，供 afterCompletion 判断是否刷新
        TOKEN_HOLDER.set(token);

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        try {
            // 仅在请求成功（无异常且 HTTP 状态码 < 400）时刷新 Token
            if (ex == null && response.getStatus() < 400) {
                String token = TOKEN_HOLDER.get();
                if (token != null) {
                    tokenService.refreshToken(token);
                }
            }
        } finally {
            TOKEN_HOLDER.remove();
            AuthenticationContextHolder.clearContext();
        }
    }

    private void writeJsonResponse(HttpServletResponse response, int status, ApiResponse<?> result)
            throws Exception {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}

package com.epilogue.admin.common.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Servlet 工具类，在非 Controller 层获取当前请求/响应对象
 *
 * @author epilogue
 */
public class ServletUtils {

    /**
     * 是否信任 X-Forwarded-For / X-Real-IP 代理头。
     * <p>仅当应用部署在会主动重写这些头的受信反向代理（如 Nginx）之后时才应置为 true；
     * 直接暴露时必须为 false，否则客户端可伪造该头绕过基于 IP 的限流或锁定他人 IP。</p>
     */
    private static volatile boolean trustProxyHeaders = false;

    /** 由 Spring 在启动时注入配置开关（默认 false，安全优先）。 */
    @Component
    static class TrustProxyConfigurer {
        TrustProxyConfigurer(@Value("${app.trust-proxy-headers:false}") boolean trust) {
            ServletUtils.trustProxyHeaders = trust;
        }
    }

    public static HttpServletRequest getRequest() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attrs != null ? attrs.getRequest() : null;
    }

    public static HttpServletResponse getResponse() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attrs != null ? attrs.getResponse() : null;
    }

    /**
     * 从 HttpServletRequest 提取客户端真实 IP。
     * <p>默认只信任 TCP 连接来源 {@code getRemoteAddr()}；仅在明确配置受信代理
     * （{@code app.trust-proxy-headers=true}）时才采信 X-Forwarded-For / X-Real-IP，
     * 避免客户端伪造代理头绕过限流。</p>
     */
    public static String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        if (trustProxyHeaders) {
            String ip = request.getHeader("X-Forwarded-For");
            if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("X-Real-IP");
            }
            if (ip != null && !ip.isBlank() && !"unknown".equalsIgnoreCase(ip)) {
                if (ip.contains(",")) {
                    ip = ip.split(",")[0].trim();
                }
                return ip;
            }
        }
        return request.getRemoteAddr();
    }
}

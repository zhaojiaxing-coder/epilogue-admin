package com.epilogue.admin.common.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

/**
 * 请求日志过滤器，记录每个 HTTP 请求的方法、路径和耗时
 * 自动排除静态资源请求，减少日志噪音
 *
 * @author epilogue
 */
@Slf4j
@Component
public class RequestLoggingFilter implements Filter {

    /** 排除的静态资源路径前缀 */
    private static final List<String> EXCLUDE_PREFIXES = List.of(
            "/profile/",
            "/swagger-ui/",
            "/v3/api-docs/",
            "/webjars/",
            "/doc.html",
            "/actuator/"
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        String uri = req.getRequestURI();

        // 跳过静态资源请求
        if (isExcluded(uri)) {
            chain.doFilter(request, response);
            return;
        }

        long start = System.currentTimeMillis();
        chain.doFilter(request, response);
        long elapsed = System.currentTimeMillis() - start;
        log.info("{} {} - {}ms", req.getMethod(), uri, elapsed);
    }

    private boolean isExcluded(String uri) {
        return EXCLUDE_PREFIXES.stream().anyMatch(uri::startsWith);
    }
}

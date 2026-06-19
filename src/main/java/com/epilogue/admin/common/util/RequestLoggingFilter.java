package com.epilogue.admin.common.util;

import com.epilogue.admin.common.foundation.RequestContext;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * 请求日志过滤器，记录每个 HTTP 请求的方法、路径和耗时
 * 自动排除静态资源请求，减少日志噪音
 *
 * @author epilogue
 */
@Component
public class RequestLoggingFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    // 排除的静态资源路径前缀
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
        HttpServletResponse resp = (HttpServletResponse) response;
        String uri = req.getRequestURI();

        // 跳过静态资源请求
        if (isExcluded(uri)) {
            chain.doFilter(request, response);
            return;
        }

        String traceId = resolveTraceId(req);
        RequestContext.set(traceId, uri);
        MDC.put("traceId", traceId);
        resp.setHeader(RequestContext.TRACE_ID_HEADER, traceId);

        long start = System.currentTimeMillis();
        try {
            chain.doFilter(request, response);
        } finally {
            long elapsed = System.currentTimeMillis() - start;
            log.info("{} {} status={} cost={}ms", req.getMethod(), uri, resp.getStatus(), elapsed);
            MDC.remove("traceId");
            RequestContext.clear();
        }
    }

    private boolean isExcluded(String uri) {
        return EXCLUDE_PREFIXES.stream().anyMatch(uri::startsWith);
    }

    private String resolveTraceId(HttpServletRequest request) {
        String traceId = request.getHeader(RequestContext.TRACE_ID_HEADER);
        if (traceId == null || traceId.isBlank()) {
            return UUID.randomUUID().toString().replace("-", "");
        }
        return traceId;
    }
}

package com.epilogue.admin.common.context;

/**
 * 请求上下文，保存当前请求的链路标识和路径信息。
 *
 * <p>该类只保存轻量级请求元数据，供统一响应、异常处理和日志输出复用。</p>
 *
 * @author epilogue
 */
public final class RequestContext {

    public static final String TRACE_ID_HEADER = "X-Trace-Id";

    private static final ThreadLocal<String> TRACE_ID_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> PATH_HOLDER = new ThreadLocal<>();

    private RequestContext() {
    }

    public static void set(String traceId, String path) {
        TRACE_ID_HOLDER.set(traceId);
        PATH_HOLDER.set(path);
    }

    public static String getTraceId() {
        return TRACE_ID_HOLDER.get();
    }

    public static String getPath() {
        return PATH_HOLDER.get();
    }

    public static void clear() {
        TRACE_ID_HOLDER.remove();
        PATH_HOLDER.remove();
    }
}

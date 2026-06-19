package com.epilogue.admin.common.foundation;

import com.alibaba.ttl.TransmittableThreadLocal;

/**
 * 请求上下文，保存当前请求的链路标识和路径信息。
 *
 * <p>使用 {@link TransmittableThreadLocal} 支持跨线程池传递，确保异步任务中 traceId 不丢失。</p>
 *
 * @author epilogue
 */
public final class RequestContext {

    public static final String TRACE_ID_HEADER = "X-Trace-Id";

    private static final TransmittableThreadLocal<String> TRACE_ID_HOLDER = new TransmittableThreadLocal<>();
    private static final TransmittableThreadLocal<String> PATH_HOLDER = new TransmittableThreadLocal<>();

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

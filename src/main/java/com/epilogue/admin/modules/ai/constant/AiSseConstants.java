package com.epilogue.admin.modules.ai.constant;

/**
 * AI SSE 协议常量。
 *
 * @author epilogue
 */
public final class AiSseConstants {

    private AiSseConstants() {}

    /** SSE 连接默认超时时间：120 秒，覆盖模型查询和结果洞察的正常耗时。 */
    public static final long DEFAULT_TIMEOUT_MS = 120_000L;

    /** 禁止中间层缓存 SSE 响应，避免前端收到旧事件。 */
    public static final String HEADER_CACHE_CONTROL = "Cache-Control";
    /** Nginx 加速缓冲开关 Header；SSE 必须关闭缓冲才能实时推送。 */
    public static final String HEADER_X_ACCEL_BUFFERING = "X-Accel-Buffering";
    /** Cache-Control 取值：不缓存。 */
    public static final String CACHE_CONTROL_NO_CACHE = "no-cache";
    /** X-Accel-Buffering 取值：关闭代理缓冲。 */
    public static final String DISABLE_ACCEL_BUFFERING = "no";

    /** SSE 事件：连接建立。 */
    public static final String EVENT_CONNECTED = "connected";
    /** SSE 事件：阶段进度更新。 */
    public static final String EVENT_PROGRESS = "progress";
    /** SSE 事件：任务完成并返回结果。 */
    public static final String EVENT_DONE = "done";
    /** SSE 事件：任务失败或被拒绝。 */
    public static final String EVENT_FAILED = "failed";

    /** 事件字段：当前阶段编码。 */
    public static final String FIELD_STAGE = "stage";
    /** 事件字段：当前阶段提示文案。 */
    public static final String FIELD_MESSAGE = "message";
    /** 事件字段：当前阶段进度百分比。 */
    public static final String FIELD_PROGRESS = "progress";
    /** 事件字段：阶段附加数据。 */
    public static final String FIELD_PAYLOAD = "payload";
    /** 事件字段：最终查询响应。 */
    public static final String FIELD_RESULT = "result";
    /** 事件字段：短期任务 ID。 */
    public static final String FIELD_TASK_ID = "taskId";
    /** 任务状态查询字段：任务状态。 */
    public static final String FIELD_STATUS = "status";
    /** 任务状态查询字段：创建时间。 */
    public static final String FIELD_CREATED_AT = "createdAt";
    /** 任务状态查询字段：过期时间。 */
    public static final String FIELD_EXPIRES_AT = "expiresAt";
    /** 任务状态查询字段：是否已过期。 */
    public static final String FIELD_EXPIRED = "expired";
    /** 任务状态查询字段：失败原因。 */
    public static final String FIELD_ERROR_MESSAGE = "errorMessage";

    /** 标准完成阶段编码。 */
    public static final String STAGE_DONE = "DONE";
    /** 标准失败阶段编码。 */
    public static final String STAGE_ERROR = "ERROR";
}

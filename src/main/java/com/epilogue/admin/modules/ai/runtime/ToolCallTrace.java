package com.epilogue.admin.modules.ai.runtime;

import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;

/**
 * AI 工具调用轨迹，用于前端展示智能编排过程。
 *
 * @author epilogue
 */
@Getter
public class ToolCallTrace implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String toolName;
    private final String displayName;
    private final String status;
    private final String message;
    private final long costMs;
    private final Object payload;

    private ToolCallTrace(String toolName, String displayName, String status,
                          String message, long costMs, Object payload) {
        this.toolName = toolName;
        this.displayName = displayName;
        this.status = status;
        this.message = message;
        this.costMs = costMs;
        this.payload = payload;
    }

    public static ToolCallTrace success(String toolName, String displayName, String message,
                                        long costMs, Object payload) {
        return new ToolCallTrace(toolName, displayName, "SUCCESS", message, costMs, payload);
    }

    public static ToolCallTrace failure(String toolName, String displayName, String message,
                                        long costMs, Object payload) {
        return new ToolCallTrace(toolName, displayName, "FAILURE", message, costMs, payload);
    }
}

package com.epilogue.admin.modules.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * AI 查询任务创建响应。
 *
 * @author epilogue
 */
@Data
@AllArgsConstructor
public class AiQueryTaskResponse {

    private String taskId;
    private long expiresInSeconds;
}

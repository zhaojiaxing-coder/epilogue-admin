package com.epilogue.admin.modules.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * AI 查询任务创建响应。
 *
 * @author epilogue
 */
@Data
@AllArgsConstructor
public class AiQueryTaskResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String taskId;
    private long expiresInSeconds;
}

package com.epilogue.admin.modules.ai.service;

import com.epilogue.admin.modules.ai.model.AiQueryResult;

/**
 * AI 查询服务
 *
 * @author epilogue
 */
public interface AiQueryService {

    AiQueryResult query(String question);
}

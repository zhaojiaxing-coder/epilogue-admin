package com.epilogue.admin.context.ai.application;

import com.epilogue.admin.context.ai.application.command.Nl2SqlCommand;
import com.epilogue.admin.context.ai.domain.model.AiQueryResult;

/**
 * AI 查询应用服务接口
 *
 * @author epilogue
 */
public interface AiQueryApplicationService {

    AiQueryResult query(Nl2SqlCommand command);
}

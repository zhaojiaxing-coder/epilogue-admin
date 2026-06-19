package com.epilogue.admin.modules.ai.service;

import com.epilogue.admin.common.foundation.TableDataInfo;
import com.epilogue.admin.common.foundation.CommonPageQuery;

/**
 * AI 查询历史服务
 *
 * @author epilogue
 */
public interface AiQueryHistoryService {

    TableDataInfo listPage(CommonPageQuery query);

    void delete(Long id);

    void clear();
}

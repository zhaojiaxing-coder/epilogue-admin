package com.epilogue.admin.modules.ai.service;

import com.epilogue.admin.common.core.domain.TableDataInfo;
import com.epilogue.admin.modules.system.log.dto.CommonPageQuery;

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

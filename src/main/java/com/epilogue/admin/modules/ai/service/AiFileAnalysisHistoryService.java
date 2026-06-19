package com.epilogue.admin.modules.ai.service;

import com.epilogue.admin.common.foundation.TableDataInfo;
import com.epilogue.admin.common.foundation.CommonPageQuery;

/**
 * AI 文件分析历史服务。
 *
 * @author epilogue
 */
public interface AiFileAnalysisHistoryService {

    TableDataInfo listPage(CommonPageQuery query);

    void delete(Long id);

    void clear();
}

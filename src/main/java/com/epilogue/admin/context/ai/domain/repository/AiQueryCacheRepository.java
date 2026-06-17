package com.epilogue.admin.context.ai.domain.repository;

import com.epilogue.admin.context.ai.domain.model.AiQueryResult;

import java.util.Optional;

/**
 * AI 查询缓存仓储接口（领域层，无框架依赖）
 *
 * @author epilogue
 */
public interface AiQueryCacheRepository {

    Optional<AiQueryResult> findByExactMatch(String questionHash);

    Optional<AiQueryResult> findBySemanticSimilarity(String question);

    void save(String questionHash, AiQueryResult result, String cacheLevel);
}

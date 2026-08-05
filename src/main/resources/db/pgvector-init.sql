-- =============================================
-- PostgreSQL + pgvector 初始化脚本
-- 用于 AI 查询语义缓存。若更换 Embedding 模型，需要同步调整 vector 维度。
-- skeleton_json：候选侧 SQL 结构指纹（写缓存时用 JSqlParser 预解析），供双判据算法判据二比对。
-- =============================================

CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE IF NOT EXISTS ai_query_embedding (
    id            BIGSERIAL PRIMARY KEY,
    question_hash VARCHAR(64)  NOT NULL UNIQUE,
    question_text VARCHAR(500) NOT NULL,
    embedding     vector(1024) NOT NULL,
    sql_text      TEXT,
    result_json   TEXT,
    chart_type    VARCHAR(30),
    skeleton_json TEXT,
    cache_level   VARCHAR(20) DEFAULT 'SEMANTIC',
    created_at    TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP   DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_ai_embedding_vector
    ON ai_query_embedding
    USING ivfflat (embedding vector_cosine_ops)
    WITH (lists = 100);

CREATE INDEX IF NOT EXISTS idx_ai_embedding_hash
    ON ai_query_embedding (question_hash);

CREATE INDEX IF NOT EXISTS idx_ai_embedding_created_at
    ON ai_query_embedding (created_at);

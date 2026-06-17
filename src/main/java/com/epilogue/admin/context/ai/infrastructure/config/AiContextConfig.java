package com.epilogue.admin.context.ai.infrastructure.config;

import com.epilogue.admin.context.ai.domain.service.SqlSafetyValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * AI 上下文 Spring 配置 — 手动装配领域服务
 *
 * @author epilogue
 */
@Configuration
public class AiContextConfig {

    @Bean
    public SqlSafetyValidator sqlSafetyValidator() {
        return new SqlSafetyValidator();
    }
}

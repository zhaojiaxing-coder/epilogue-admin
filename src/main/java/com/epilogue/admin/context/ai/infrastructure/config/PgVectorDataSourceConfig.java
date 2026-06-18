package com.epilogue.admin.context.ai.infrastructure.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

/**
 * PostgreSQL + pgvector 数据源配置 — 用于语义相似度向量存储
 *
 * @author epilogue
 */
@Configuration
public class PgVectorDataSourceConfig {

    @Value("${spring.datasource.pgvector.url}")
    private String url;

    @Value("${spring.datasource.pgvector.username}")
    private String username;

    @Value("${spring.datasource.pgvector.password}")
    private String password;

    @Value("${spring.datasource.pgvector.driver-class-name:org.postgresql.Driver}")
    private String driverClassName;

    @Bean(name = "pgVectorDataSource")
    @ConditionalOnProperty(name = "spring.datasource.pgvector.enabled", havingValue = "true", matchIfMissing = true)
    public DataSource pgVectorDataSource() {
        HikariDataSource dataSource = DataSourceBuilder.create()
                .type(HikariDataSource.class)
                .url(url)
                .username(username)
                .password(password)
                .driverClassName(driverClassName)
                .build();
        dataSource.setPoolName("PgVectorHikariPool");
        dataSource.setMinimumIdle(1);
        dataSource.setMaximumPoolSize(5);
        dataSource.setMaxLifetime(1200000);
        dataSource.setIdleTimeout(300000);
        dataSource.setConnectionTimeout(20000);
        return dataSource;
    }

    @Bean(name = "pgVectorJdbcTemplate")
    public JdbcTemplate pgVectorJdbcTemplate(DataSource pgVectorDataSource) {
        return new JdbcTemplate(pgVectorDataSource);
    }
}

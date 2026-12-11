package com.epilogue.admin.modules.ai.config;

import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

/**
 * NL2SQL 只读数据源配置 — 使用独立的只读数据库账号，纵深防御
 *
 * @author epilogue
 */
@Configuration
public class ReadOnlyDataSourceConfig {

    private static final Logger log = LoggerFactory.getLogger(ReadOnlyDataSourceConfig.class);

    @Value("${spring.datasource.readonly.url:${spring.datasource.url}}")
    private String url;

    @Value("${spring.datasource.readonly.username:${spring.datasource.username}}")
    private String username;

    @Value("${spring.datasource.readonly.password:${spring.datasource.password}}")
    private String password;

    @Value("${spring.datasource.readonly.driver-class-name:com.mysql.cj.jdbc.Driver}")
    private String driverClassName;

    /** 主数据源账号；用于检测只读配置是否退化为可写账号。 */
    @Value("${spring.datasource.username:}")
    private String primaryUsername;

    @Value("${ai.nl2sql.cache.max-results:500}")
    private int maxResults;

    @Bean(name = "readOnlyDataSource")
    @ConditionalOnProperty(name = "spring.datasource.readonly.enabled", havingValue = "true", matchIfMissing = true)
    public DataSource readOnlyDataSource() {
        HikariDataSource dataSource = DataSourceBuilder.create()
                .type(HikariDataSource.class)
                .url(url)
                .username(username)
                .password(password)
                .driverClassName(driverClassName)
                .build();
        dataSource.setPoolName("ReadOnlyHikariPool");
        dataSource.setMinimumIdle(2);
        dataSource.setMaximumPoolSize(10);
        dataSource.setMaxLifetime(1200000);
        dataSource.setIdleTimeout(300000);
        dataSource.setConnectionTimeout(20000);
        // 纵深防御：即使账号本身可写，也把连接会话置为只读事务，避免 NL2SQL 链路产生写入。
        dataSource.setReadOnly(true);
        if (username != null && username.equals(primaryUsername)) {
            log.warn("AI 只读数据源与主数据源使用同一账号（{}），已强制会话只读；生产环境应配置独立的只读账号",
                    username);
        }
        return dataSource;
    }

    @Bean(name = "readOnlyJdbcTemplate")
    public JdbcTemplate readOnlyJdbcTemplate(DataSource readOnlyDataSource) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(readOnlyDataSource);
        jdbcTemplate.setMaxRows(maxResults);
        jdbcTemplate.setFetchSize(maxResults);
        return jdbcTemplate;
    }
}

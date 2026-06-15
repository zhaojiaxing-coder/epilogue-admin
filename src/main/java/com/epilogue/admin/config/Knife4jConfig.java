package com.epilogue.admin.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Knife4j / SpringDoc OpenAPI 文档配置
 *
 * @author epilogue
 */
@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Epilogue Admin API")
                        .version("1.0")
                        .description("通用后台管理系统 API 文档")
                        .contact(new Contact().name("admin").email("admin@example.com")));
    }
}

package com.epilogue.admin.modules.auth.config;

import com.epilogue.admin.modules.auth.mapper.UserMapper;
import com.epilogue.admin.modules.auth.service.AuthenticationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 认证上下文 Spring 配置
 *
 * @author epilogue
 */
@Configuration
public class AuthContextConfig {

    @Bean
    public AuthenticationService authenticationService(UserMapper userMapper) {
        return new AuthenticationService(userMapper);
    }
}

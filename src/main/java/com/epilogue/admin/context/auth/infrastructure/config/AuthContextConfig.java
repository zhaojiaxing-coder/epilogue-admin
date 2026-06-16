package com.epilogue.admin.context.auth.infrastructure.config;

import com.epilogue.admin.context.auth.domain.repository.UserRepository;
import com.epilogue.admin.context.auth.domain.service.AuthenticationService;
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
    public AuthenticationService authenticationService(UserRepository userRepository) {
        return new AuthenticationService(userRepository);
    }
}

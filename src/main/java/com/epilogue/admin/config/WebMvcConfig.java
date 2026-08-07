package com.epilogue.admin.config;

import com.epilogue.admin.common.foundation.Constants;
import com.epilogue.admin.common.security.AuthenticationInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置：注册认证拦截器 + 上传文件静态资源映射
 *
 * @author epilogue
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private AuthenticationInterceptor authenticationInterceptor;

    // 注册认证拦截器，排除登录、文档等无需认证的路径
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authenticationInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/api/login",           // 登录接口
                        "/api/register",        // 用户注册（免登录）
                        "/api/forgot-password", // 忘记密码（免登录，预留信息核验）
                        "/api/ai/query-tasks/*/stream", // AI 查询任务 SSE 订阅，使用短期 taskId 校验
                        "/api/notification/subscribe",  // 通知 SSE 订阅，使用短期一次性票据校验
                        "/swagger-ui/**",       // Knife4j 文档
                        "/v3/api-docs/**",      // OpenAPI 文档
                        "/doc.html",            // Knife4j 文档页
                        "/webjars/**",          // 静态资源
                        "/profile/**"           // 上传文件访问
                );
    }

    // 映射上传文件目录到 URL 路径 /profile/**
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(Constants.RESOURCE_PREFIX + "/**")
                .addResourceLocations("file:" + System.getProperty("user.dir") + "/"
                        + Constants.UPLOAD_PATH + "/");
    }
}

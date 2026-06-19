package com.epilogue.admin.config;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitTemplate 兜底配置。
 *
 * <p>开发 / 测试环境可能通过 spring.autoconfigure.exclude 关闭 RabbitMQ 自动配置，
 * 但认证服务仍依赖 RabbitTemplate 发布登录事件。提供一个 No-Op 兜底 Bean，
 * 让应用上下文和单元测试可以正常启动；真正启用 RabbitMQ 时仍优先使用自动配置的模板。</p>
 *
 * @author epilogue
 */
@Configuration
public class RabbitTemplateFallbackConfig {

    @Bean
    @ConditionalOnMissingBean(RabbitTemplate.class)
    public RabbitTemplate rabbitTemplate() {
        return new NoOpRabbitTemplate();
    }

    /**
     * 无连接工厂的 RabbitTemplate 兜底实现。
     *
     * <p>RabbitTemplate 默认初始化会强制校验 ConnectionFactory；测试环境只需要满足
     * AuthServiceImpl 的构造依赖，不应该因为未配置 RabbitMQ 而导致上下文加载失败。</p>
     */
    private static class NoOpRabbitTemplate extends RabbitTemplate {
        @Override
        public void afterPropertiesSet() {
            // No-op fallback: skip ConnectionFactory validation when RabbitMQ auto config is disabled.
        }

        @Override
        public void convertAndSend(String exchange, String routingKey, Object object) {
            // No-op fallback: login event publishing is optional and should not block tests/dev startup.
        }
    }
}

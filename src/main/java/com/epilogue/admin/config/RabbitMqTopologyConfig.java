package com.epilogue.admin.config;

import com.epilogue.admin.common.foundation.Constants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 拓扑声明：登录事件的交换机、队列、绑定与死信队列。
 *
 * <p>此前代码依赖 broker 上「恰好已存在」这些资源，一旦不存在会导致监听器启动失败、
 * 或消息发送到未绑定队列的交换机而被静默丢弃。这里显式声明交换机/队列/绑定 Bean，
 * 由 Spring AMQP 在启动时自动创建（幂等），保证发送方与消费方的拓扑一致。</p>
 *
 * <p>仅当 RabbitMQ 自动配置真正生效（存在 ConnectionFactory）时才声明，避免测试/开发
 * 环境关闭 MQ 时报错——与 {@link RabbitTemplateFallbackConfig} 的 No-Op 兜底互补。</p>
 *
 * @author epilogue
 */
@Configuration
@ConditionalOnClass(name = "org.springframework.amqp.rabbit.connection.ConnectionFactory")
@ConditionalOnBean(type = "org.springframework.amqp.rabbit.connection.ConnectionFactory")
public class RabbitMqTopologyConfig {

    /** 死信交换机与队列名，承接消费失败/超限的登录事件，避免直接丢弃。 */
    public static final String LOGIN_EVENT_DLX = Constants.LOGIN_EVENT_EXCHANGE + ".dlx";
    public static final String LOGIN_EVENT_DLQ = Constants.LOGIN_EVENT_QUEUE + ".dlq";

    /** 登录事件交换机：fanout（发送方路由键为空，广播到绑定队列）。 */
    @Bean
    public FanoutExchange loginEventExchange() {
        return new FanoutExchange(Constants.LOGIN_EVENT_EXCHANGE, true, false);
    }

    /** 登录事件主队列，持久化，并配置死信路由。 */
    @Bean
    public Queue loginEventQueue() {
        return QueueBuilder.durable(Constants.LOGIN_EVENT_QUEUE)
                .withArgument("x-dead-letter-exchange", LOGIN_EVENT_DLX)
                .build();
    }

    @Bean
    public Binding loginEventBinding() {
        return BindingBuilder.bind(loginEventQueue()).to(loginEventExchange());
    }

    /** 死信交换机与队列，便于排查消费失败的登录事件。 */
    @Bean
    public FanoutExchange loginEventDlx() {
        return new FanoutExchange(LOGIN_EVENT_DLX, true, false);
    }

    @Bean
    public Queue loginEventDlq() {
        return QueueBuilder.durable(LOGIN_EVENT_DLQ).build();
    }

    @Bean
    public Binding loginEventDlqBinding() {
        return BindingBuilder.bind(loginEventDlq()).to(loginEventDlx());
    }
}

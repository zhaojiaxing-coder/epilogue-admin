package com.epilogue.admin.config;

import com.alibaba.ttl.TtlRunnable;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * 异步任务线程池配置，集成阿里 TTL 实现 ThreadLocal 跨线程传递。
 *
 * <p>通过 {@link TtlRunnable} 包装所有异步任务，确保 RequestContext、
 * AuthenticationContextHolder 等 ThreadLocal 上下文在 @Async 方法中不丢失。</p>
 *
 * @author epilogue
 */
@Configuration
public class AsyncConfig implements AsyncConfigurer {

    @Override
    @Bean(name = "taskExecutor")
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(16);
        executor.setQueueCapacity(256);
        executor.setThreadNamePrefix("async-");
        executor.setTaskDecorator(ttlTaskDecorator());
        executor.setRejectedExecutionHandler(new java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    @Bean
    public TaskDecorator ttlTaskDecorator() {
        return runnable -> TtlRunnable.get(runnable, false, true);
    }
}

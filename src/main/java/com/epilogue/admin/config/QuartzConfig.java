package com.epilogue.admin.config;

import com.epilogue.admin.shared.infrastructure.event.impl.OutboxRelayJob;
import org.quartz.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Quartz 定时任务配置
 *
 * @author epilogue
 */
@Configuration
public class QuartzConfig {

    @Bean
    public JobDetail outboxRelayJobDetail() {
        return JobBuilder.newJob(OutboxRelayJob.class)
                .withIdentity("outboxRelayJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger outboxRelayTrigger() {
        return TriggerBuilder.newTrigger()
                .forJob(outboxRelayJobDetail())
                .withIdentity("outboxRelayTrigger")
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withIntervalInSeconds(5)
                        .repeatForever())
                .build();
    }
}

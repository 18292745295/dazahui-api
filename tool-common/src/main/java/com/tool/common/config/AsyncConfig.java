package com.tool.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class AsyncConfig {
    @Bean(name = "removeImgExecutor")
    public Executor removeImgExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);          // 核心线程数
        executor.setMaxPoolSize(4);           // 最大线程数
        executor.setQueueCapacity(20);        // 等待队列容量
        executor.setThreadNamePrefix("removeImg-");
        executor.initialize();
        return executor;
    }
}
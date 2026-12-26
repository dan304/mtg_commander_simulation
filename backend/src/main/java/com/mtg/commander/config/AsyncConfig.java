package com.mtg.commander.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Configuration for asynchronous task execution, specifically for AI message processing.
 */
@Configuration
@EnableAsync
@EnableScheduling
public class AsyncConfig {

    /**
     * Thread pool executor for AI message processing via Ollama.
     * <p>
     * Configured with a small pool size since Ollama calls are I/O bound and we want to
     * limit concurrent model invocations. The queue capacity allows buffering multiple messages
     * without rejecting them immediately.
     */
    @Bean(name = "aiMessageExecutor")
    public Executor aiMessageExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(10);
        executor.setThreadNamePrefix("ai-msg-");
        executor.initialize();
        return executor;
    }
}
package com.example.base.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@Configuration
@EnableAsync
public class AsyncConfig {
    private final AsyncExecutorProperties properties;
    private final RatingExecutorProperties ratingExecutorProperties;
    private final NotificationExecutorProperties notificationExecutorProperties;

    @Autowired
    public AsyncConfig(AsyncExecutorProperties properties,
                       RatingExecutorProperties ratingExecutorProperties,
                       NotificationExecutorProperties notificationExecutorProperties) {
        this.properties = properties;
        this.ratingExecutorProperties = ratingExecutorProperties;
        this.notificationExecutorProperties = notificationExecutorProperties;
    }

    @Bean(name = "ratingTaskExecutor")
    public Executor ratingTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(ratingExecutorProperties.getCorePoolSize());
        executor.setMaxPoolSize(ratingExecutorProperties.getMaxPoolSize());
        executor.setQueueCapacity(ratingExecutorProperties.getQueueCapacity());
        executor.setThreadNamePrefix(ratingExecutorProperties.getThreadNamePrefix());
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy()); // Run in calling thread if queue is full
        executor.initialize();
        return executor;
    }

    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(properties.getCorePoolSize());
        executor.setMaxPoolSize(properties.getMaxPoolSize());
        executor.setQueueCapacity(properties.getQueueCapacity());
        executor.setThreadNamePrefix(properties.getThreadNamePrefix());
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    @Bean(name = "notificationExecutor")
    public Executor notificationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(notificationExecutorProperties.getCorePoolSize());
        executor.setMaxPoolSize(notificationExecutorProperties.getMaxPoolSize());
        executor.setQueueCapacity(notificationExecutorProperties.getQueueCapacity());
        executor.setThreadNamePrefix(notificationExecutorProperties.getThreadNamePrefix());
        executor.initialize();
        return executor;
    }
}

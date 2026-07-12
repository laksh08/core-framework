package com.enterprise.framework.rest.threading;

import com.enterprise.framework.rest.config.RestProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * Provides VirtualThreadConfig capabilities for the enterprise framework.
 */
@Configuration
@ConditionalOnProperty(prefix = "framework.rest", name = "virtual-threads-enabled", havingValue = "true", matchIfMissing = true)
public class VirtualThreadConfig {

    @Bean(name = "frameworkVirtualThreadExecutor")
    @ConditionalOnMissingBean(name = "frameworkVirtualThreadExecutor")
    public AsyncTaskExecutor frameworkVirtualThreadExecutor(RestProperties properties) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setThreadNamePrefix("framework-vt-");
        executor.setVirtualThreads(properties.isVirtualThreadsEnabled());
        executor.initialize();
        return executor;
    }
}

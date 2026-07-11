package com.enterprise.framework.rest.web;

import com.enterprise.framework.rest.config.RestProperties;
import com.enterprise.framework.rest.versioning.ApiVersionInterceptor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Provides FrameworkWebMvcConfiguration capabilities for the enterprise framework.
 */
@Configuration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class FrameworkWebMvcConfiguration implements WebMvcConfigurer {

    private final HeaderInterceptor headerInterceptor;
    private final ApiVersionInterceptor apiVersionInterceptor;
    private final RestProperties restProperties;

    public FrameworkWebMvcConfiguration(
            HeaderInterceptor headerInterceptor,
            ApiVersionInterceptor apiVersionInterceptor,
            RestProperties restProperties
    ) {
        this.headerInterceptor = headerInterceptor;
        this.apiVersionInterceptor = apiVersionInterceptor;
        this.restProperties = restProperties;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(headerInterceptor).order(0);
        registry.addInterceptor(apiVersionInterceptor).order(1);
    }

    @Bean(name = "applicationTaskExecutor")
    @org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean(name = "applicationTaskExecutor")
    public AsyncTaskExecutor applicationTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setThreadNamePrefix("framework-rest-");
        if (restProperties.isVirtualThreadsEnabled()) {
            executor.setVirtualThreads(true);
        }
        executor.initialize();
        return executor;
    }
}

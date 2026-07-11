package com.enterprise.framework.service.web;

import com.enterprise.framework.service.versioning.ApiVersionInterceptor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class FrameworkWebMvcConfiguration implements WebMvcConfigurer {

    private final HeaderInterceptor headerInterceptor;
    private final ApiVersionInterceptor apiVersionInterceptor;
    private final com.enterprise.framework.service.config.ServiceProperties serviceProperties;

    public FrameworkWebMvcConfiguration(
            HeaderInterceptor headerInterceptor,
            ApiVersionInterceptor apiVersionInterceptor,
            com.enterprise.framework.service.config.ServiceProperties serviceProperties
    ) {
        this.headerInterceptor = headerInterceptor;
        this.apiVersionInterceptor = apiVersionInterceptor;
        this.serviceProperties = serviceProperties;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(headerInterceptor).order(0);
        registry.addInterceptor(apiVersionInterceptor).order(1);
    }

    @org.springframework.context.annotation.Bean(name = "applicationTaskExecutor")
    @org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean(name = "applicationTaskExecutor")
    public AsyncTaskExecutor applicationTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setThreadNamePrefix("framework-");
        if (serviceProperties.isVirtualThreadsEnabled()) {
            executor.setVirtualThreads(true);
        }
        executor.initialize();
        return executor;
    }
}

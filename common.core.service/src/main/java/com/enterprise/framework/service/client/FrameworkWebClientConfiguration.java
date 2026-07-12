package com.enterprise.framework.service.client;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Provides FrameworkWebClientConfiguration capabilities for the enterprise framework.
 */
@Configuration
@ConditionalOnClass(WebClient.class)
public class FrameworkWebClientConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public WebClient frameworkWebClient(WebClient.Builder builder) {
        return builder.build();
    }
}

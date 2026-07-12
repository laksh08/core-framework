package com.enterprise.framework.service.client;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/**
 * Provides FrameworkRestClientConfiguration capabilities for the enterprise framework.
 */
@Configuration
public class FrameworkRestClientConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public RestTemplate frameworkRestTemplate(RestTemplateBuilder builder) {
        return builder
                .connectTimeout(Duration.ofSeconds(5))
                .readTimeout(Duration.ofSeconds(30))
                .build();
    }

    @Bean
    @ConditionalOnMissingBean
    public RestClient frameworkRestClient(RestClient.Builder builder) {
        return builder.build();
    }
}

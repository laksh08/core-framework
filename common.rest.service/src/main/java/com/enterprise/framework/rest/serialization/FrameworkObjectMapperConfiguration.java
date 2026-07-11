package com.enterprise.framework.rest.serialization;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.List;

/**
 * Provides FrameworkObjectMapperConfiguration capabilities for the enterprise framework.
 */
@Configuration
public class FrameworkObjectMapperConfiguration {

    @Bean
    @Primary
    @ConditionalOnMissingBean(name = "frameworkObjectMapper")
    public ObjectMapper frameworkObjectMapper(
            ObjectMapper springObjectMapper,
            List<JacksonCustomizer> customizers
    ) {
        springObjectMapper.registerModule(new JavaTimeModule());
        springObjectMapper.registerModule(new FrameworkModule());
        springObjectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        springObjectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        springObjectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        customizers.forEach(customizer -> customizer.customize(springObjectMapper));
        return springObjectMapper;
    }
}

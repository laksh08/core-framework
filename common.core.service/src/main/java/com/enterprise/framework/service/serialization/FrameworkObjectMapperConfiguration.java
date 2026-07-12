package com.enterprise.framework.service.serialization;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Framework {@link ObjectMapper} with non-null serialization.
 */
@Configuration
public class FrameworkObjectMapperConfiguration {

    @Bean
    @Primary
    @ConditionalOnMissingBean(name = "frameworkObjectMapper")
    public ObjectMapper frameworkObjectMapper(ObjectMapper springObjectMapper) {
        springObjectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        springObjectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        springObjectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        return springObjectMapper;
    }
}

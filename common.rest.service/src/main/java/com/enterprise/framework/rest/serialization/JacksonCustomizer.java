package com.enterprise.framework.rest.serialization;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * SPI for customizing the framework {@link ObjectMapper}.
 */
public interface JacksonCustomizer {

    void customize(ObjectMapper objectMapper);
}

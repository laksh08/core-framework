package com.enterprise.framework.rest.serialization;

import com.enterprise.framework.core.model.UnifiedErrorResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;

/**
 * Applies unified response serialization rules to the framework ObjectMapper.
 */
public class UnifiedResponseSerializationCustomizer implements JacksonCustomizer {

    @Override
    public void customize(ObjectMapper objectMapper) {
        objectMapper.addMixIn(UnifiedErrorResponse.class, UnifiedErrorResponseMixin.class);
        objectMapper.setSerializationInclusion(Include.NON_NULL);
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private abstract static class UnifiedErrorResponseMixin {
    }
}

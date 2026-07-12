package com.enterprise.framework.service.serialization;

import com.enterprise.framework.core.model.ReturnStatus;
import com.enterprise.framework.core.model.UnifiedErrorResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

/**
 * Applies Jackson NON_NULL inclusion to unified response types.
 */
@Component
public class UnifiedResponseSerializationCustomizer {

    private final ObjectMapper objectMapper;

    public UnifiedResponseSerializationCustomizer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    void customize() {
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.addMixIn(ReturnStatus.class, NonNullMixin.class);
        objectMapper.addMixIn(UnifiedErrorResponse.class, NonNullMixin.class);
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private abstract static class NonNullMixin {
    }
}

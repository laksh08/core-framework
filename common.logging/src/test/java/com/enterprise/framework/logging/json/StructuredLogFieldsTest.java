package com.enterprise.framework.logging.json;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link StructuredLogFields}.
 */
class StructuredLogFieldsTest {

    @Test
    void definesCanonicalFieldNames() {
        assertThat(StructuredLogFields.CORRELATION_ID).isEqualTo("correlationId");
        assertThat(StructuredLogFields.SERVICE_NAME).isEqualTo("serviceName");
        assertThat(StructuredLogFields.TRACE_ID).isEqualTo("traceId");
    }
}

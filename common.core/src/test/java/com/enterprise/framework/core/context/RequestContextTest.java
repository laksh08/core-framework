package com.enterprise.framework.core.context;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RequestContextTest {

    @Test
    void bindsScopedValueAcrossVirtualThread() throws Exception {
        var context = RequestContext.of("corr-123", "v1", java.util.Map.of("X-Test", "a"));

        RequestContext.runWith(context, () -> {
            assertThat(RequestContext.current()).isPresent();
            assertThat(RequestContext.current().orElseThrow().correlationId()).isEqualTo("corr-123");
            assertThat(RequestContext.current().orElseThrow().apiVersion()).isEqualTo("v1");
        });
    }
}

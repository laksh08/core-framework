package com.enterprise.framework.logging.correlation;

import com.enterprise.framework.logging.mdc.MdcManager;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link CorrelationIdContext}.
 */
class CorrelationIdContextTest {

    @Test
    void readsCorrelationIdFromMdc() {
        MdcManager mdcManager = new MdcManager();
        CorrelationIdContext context = new CorrelationIdContext(mdcManager);
        mdcManager.put(MdcManager.CORRELATION_ID, "abc-12345678");
        assertThat(context.getCurrentId()).contains("abc-12345678");
        assertThat(context.getCurrentIdOrDefault("fallback")).isEqualTo("abc-12345678");
    }
}

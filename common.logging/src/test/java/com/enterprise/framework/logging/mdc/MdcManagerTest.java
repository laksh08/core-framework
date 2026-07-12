package com.enterprise.framework.logging.mdc;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class MdcManagerTest {

    private final MdcManager mdcManager = new MdcManager();

    @AfterEach
    void tearDown() {
        MDC.clear();
    }

    @Test
    void putsAndClearsValues() {
        mdcManager.put(MdcManager.CORRELATION_ID, "abc-123");
        assertThat(mdcManager.get(MdcManager.CORRELATION_ID)).contains("abc-123");
        mdcManager.clear();
        assertThat(mdcManager.get(MdcManager.CORRELATION_ID)).isEmpty();
    }

    @Test
    void runsWithTemporaryContext() {
        mdcManager.put(MdcManager.CORRELATION_ID, "original");
        mdcManager.runWithContext(Map.of(MdcManager.CORRELATION_ID, "temporary"), () ->
                assertThat(mdcManager.get(MdcManager.CORRELATION_ID)).contains("temporary"));
        assertThat(mdcManager.get(MdcManager.CORRELATION_ID)).contains("original");
    }
}

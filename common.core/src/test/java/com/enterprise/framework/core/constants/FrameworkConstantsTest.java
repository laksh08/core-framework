package com.enterprise.framework.core.constants;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link FrameworkConstants}.
 */
class FrameworkConstantsTest {

    @Test
    void headerNamesAreDefined() {
        assertThat(FrameworkConstants.HEADER_CORRELATION_ID).isNotBlank();
        assertThat(FrameworkConstants.RETURN_CODE_PASS).isEqualTo("P");
        assertThat(FrameworkConstants.RETURN_CODE_FAIL).isEqualTo("F");
    }
}

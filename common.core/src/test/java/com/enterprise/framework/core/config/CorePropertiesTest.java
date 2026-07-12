package com.enterprise.framework.core.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link CoreProperties}.
 */
class CorePropertiesTest {

    @Test
    void defaultsAreApplied() {
        var properties = new CoreProperties();
        assertThat(properties.getDefaultApiVersion()).isNotBlank();
    }
}

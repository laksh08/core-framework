package com.enterprise.framework.logging.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link LoggingProperties}.
 */
class LoggingPropertiesTest {

    @Test
    void defaultsEnableLogging() {
        LoggingProperties properties = new LoggingProperties();
        assertThat(properties.isEnabled()).isTrue();
        assertThat(properties.getMasking()).isNotNull();
    }
}

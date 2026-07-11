package com.enterprise.framework.rest.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link RestProperties}.
 */
class RestPropertiesTest {

    @Test
    void defaultsAreEnabled() {
        RestProperties properties = new RestProperties();
        assertThat(properties.isVirtualThreadsEnabled()).isTrue();
        assertThat(properties.getSecurity()).isNotNull();
        assertThat(properties.getOpenapi()).isNotNull();
    }
}

package com.enterprise.framework.soap.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link SoapProperties}.
 */
class SoapPropertiesTest {

    @Test
    void defaultsAreEnabled() {
        SoapProperties properties = new SoapProperties();
        assertThat(properties.isEnabled()).isTrue();
        assertThat(properties.getServletMapping()).isEqualTo("/ws/*");
        assertThat(properties.getJaxbPackages()).isNotEmpty();
    }
}

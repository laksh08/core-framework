package com.enterprise.framework.all.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FrameworkAllAutoConfigurationTest {

    @Test
    void aggregatesAllFrameworkConfigurations() {
        assertThat(FrameworkAllAutoConfiguration.class.getAnnotations())
                .anyMatch(annotation -> annotation.annotationType().getSimpleName().equals("Import"));
    }
}

package com.enterprise.framework.rest.serialization;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link FrameworkModule}.
 */
class FrameworkModuleTest {

    @Test
    void exposesModuleName() {
        FrameworkModule module = new FrameworkModule();
        assertThat(module.getModuleName()).isEqualTo("framework-module");
    }
}

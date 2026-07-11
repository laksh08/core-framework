package com.enterprise.framework.service.config;

import com.enterprise.framework.service.validation.HeaderValidator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for service configuration defaults.
 */
class CommonCoreServiceAutoConfigurationTest {

    @Test
    void headerValidatorUsesServiceProperties() {
        ServiceProperties properties = new ServiceProperties();
        HeaderValidator validator = new HeaderValidator(properties);
        assertThat(validator.resolveOrGenerateCorrelationId(java.util.Map.of()))
                .isNotBlank();
    }
}

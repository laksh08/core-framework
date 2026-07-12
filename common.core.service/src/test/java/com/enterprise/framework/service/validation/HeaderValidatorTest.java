package com.enterprise.framework.service.validation;

import com.enterprise.framework.core.exception.ValidationException;
import com.enterprise.framework.service.config.ServiceProperties;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HeaderValidatorTest {

    @Test
    void rejectsMissingCorrelationIdWhenValidationEnabled() {
        ServiceProperties properties = new ServiceProperties();
        properties.getValidation().setValidateCorrelationId(true);
        var validator = new HeaderValidator(properties);

        assertThatThrownBy(() -> validator.validate(Map.of()))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("correlation");
    }

    @Test
    void generatesCorrelationIdWhenAbsent() {
        ServiceProperties properties = new ServiceProperties();
        var validator = new HeaderValidator(properties);

        String id = validator.resolveOrGenerateCorrelationId(Map.of());
        assertThat(id).isNotEmpty();
    }
}

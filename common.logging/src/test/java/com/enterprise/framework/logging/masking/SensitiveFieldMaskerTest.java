package com.enterprise.framework.logging.masking;

import com.enterprise.framework.logging.config.LoggingProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SensitiveFieldMaskerTest {

    private SensitiveFieldMasker masker;

    @BeforeEach
    void setUp() {
        LoggingProperties properties = new LoggingProperties();
        masker = new SensitiveFieldMasker(properties);
    }

    @Test
    void masksCardNumberKeepingLastFour() {
        String masked = masker.maskValue("cardNumber", "4111111111111111");
        assertThat(masked).endsWith("1111").startsWith("************");
    }

    @Test
    void masksBearerToken() {
        String masked = masker.mask("Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.payload.signature");
        assertThat(masked).contains("Authorization").doesNotContain("payload");
    }

    @Test
    void masksPasswordInKeyValueFormat() {
        String masked = masker.mask("password=SuperSecret123");
        assertThat(masked).doesNotContain("SuperSecret123");
    }

    @Test
    void masksSsnPattern() {
        String masked = masker.mask("ssn: 123-45-6789");
        assertThat(masked).endsWith("6789");
    }
}

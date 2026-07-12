package com.enterprise.framework.service.integrity;

import com.enterprise.framework.service.config.ServiceProperties;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MessageIntegrityVerifierTest {

    @Test
    void verifiesSha256Hash() {
        ServiceProperties properties = new ServiceProperties();
        properties.getIntegrity().setEnabled(true);
        properties.getIntegrity().setAlgorithm("SHA256");
        var verifier = new MessageIntegrityVerifier(properties);

        String payload = "hello-world";
        String hash = verifier.compute(payload, IntegrityAlgorithm.SHA256);

        assertThat(verifier.verify(payload, hash, "SHA256")).isTrue();
        assertThat(verifier.verify(payload, "invalid", "SHA256")).isFalse();
    }

    @Test
    void verifiesHmacSha256() {
        ServiceProperties properties = new ServiceProperties();
        properties.getIntegrity().setEnabled(true);
        properties.getIntegrity().setSecret("secret-key");
        var verifier = new MessageIntegrityVerifier(properties);

        String payload = "signed-payload";
        String hash = verifier.compute(payload, IntegrityAlgorithm.HMAC_SHA256);

        assertThat(verifier.verify(payload, hash, "HMAC_SHA256")).isTrue();
    }
}

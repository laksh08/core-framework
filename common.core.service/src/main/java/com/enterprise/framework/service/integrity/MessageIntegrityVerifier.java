package com.enterprise.framework.service.integrity;

import com.enterprise.framework.core.exception.ValidationException;
import com.enterprise.framework.service.config.ServiceProperties;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.codec.digest.HmacAlgorithms;
import org.apache.commons.codec.digest.HmacUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Verifies message integrity using SHA256, SHA512, or HMAC algorithms.
 */
@Component
public class MessageIntegrityVerifier {

    private final ServiceProperties serviceProperties;

    public MessageIntegrityVerifier(ServiceProperties serviceProperties) {
        this.serviceProperties = serviceProperties;
    }

    public boolean verify(String payload, String providedHash, String algorithmHeader) {
        if (!serviceProperties.getIntegrity().isEnabled()) {
            return true;
        }
        if (!StringUtils.hasText(providedHash)) {
            return false;
        }
        String algorithm = algorithmHeader == null
                ? serviceProperties.getIntegrity().getAlgorithm()
                : algorithmHeader;
        String computed = compute(payload, IntegrityAlgorithm.valueOf(algorithm.toUpperCase(Locale.ROOT)));
        return constantTimeEquals(computed, providedHash);
    }

    public void verifyOrThrow(String payload, String providedHash, String algorithmHeader) {
        if (!verify(payload, providedHash, algorithmHeader)) {
            throw new ValidationException("Message integrity verification failed");
        }
    }

    public String compute(String payload, IntegrityAlgorithm algorithm) {
        byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);
        return switch (algorithm) {
            case SHA256 -> DigestUtils.sha256Hex(bytes);
            case SHA512 -> DigestUtils.sha512Hex(bytes);
            case HMAC_SHA256 -> new HmacUtils(HmacAlgorithms.HMAC_SHA_256,
                    serviceProperties.getIntegrity().getSecret()).hmacHex(bytes);
            case HMAC_SHA512 -> new HmacUtils(HmacAlgorithms.HMAC_SHA_512,
                    serviceProperties.getIntegrity().getSecret()).hmacHex(bytes);
        };
    }

    private boolean constantTimeEquals(String left, String right) {
        if (left == null || right == null || left.length() != right.length()) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < left.length(); i++) {
            result |= left.charAt(i) ^ right.charAt(i);
        }
        return result == 0;
    }
}

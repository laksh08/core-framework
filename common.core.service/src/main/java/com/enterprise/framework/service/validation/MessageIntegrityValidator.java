package com.enterprise.framework.service.validation;

import com.enterprise.framework.core.constants.FrameworkConstants;
import com.enterprise.framework.core.exception.ValidationException;
import com.enterprise.framework.service.config.ServiceProperties;
import com.enterprise.framework.service.integrity.MessageIntegrityVerifier;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Validates correlation id and optional message integrity headers.
 */
@Component
public class MessageIntegrityValidator {

    private final HeaderValidator headerValidator;
    private final MessageIntegrityVerifier messageIntegrityVerifier;
    private final ServiceProperties serviceProperties;

    public MessageIntegrityValidator(
            HeaderValidator headerValidator,
            MessageIntegrityVerifier messageIntegrityVerifier,
            ServiceProperties serviceProperties
    ) {
        this.headerValidator = headerValidator;
        this.messageIntegrityVerifier = messageIntegrityVerifier;
        this.serviceProperties = serviceProperties;
    }

    public void validate(Map<String, String> headers, String payload) {
        headerValidator.validate(headers);
        if (!serviceProperties.getIntegrity().isEnabled()) {
            return;
        }
        String hash = headers.get(FrameworkConstants.HEADER_MESSAGE_INTEGRITY);
        String algorithm = headers.get(FrameworkConstants.HEADER_MESSAGE_INTEGRITY_ALGORITHM);
        messageIntegrityVerifier.verifyOrThrow(payload == null ? "" : payload, hash, algorithm);
    }
}

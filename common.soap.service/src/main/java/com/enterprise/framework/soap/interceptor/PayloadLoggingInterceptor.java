package com.enterprise.framework.soap.interceptor;

import com.enterprise.framework.logging.masking.LogMasker;
import com.enterprise.framework.soap.config.SoapProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ws.WebServiceMessage;
import org.springframework.ws.context.MessageContext;
import org.springframework.ws.server.EndpointInterceptor;
import org.springframework.ws.soap.saaj.SaajSoapMessage;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Logs SOAP request and response payloads with optional masking.
 */
public class PayloadLoggingInterceptor implements EndpointInterceptor {

    private static final Logger log = LoggerFactory.getLogger(PayloadLoggingInterceptor.class);

    private final SoapProperties.Logging loggingProperties;
    private final LogMasker logMasker;

    public PayloadLoggingInterceptor(SoapProperties properties, LogMasker logMasker) {
        this.loggingProperties = properties.getLogging();
        this.logMasker = logMasker;
    }

    @Override
    public boolean handleRequest(MessageContext messageContext, Object endpoint) {
        if (loggingProperties.isEnabled()) {
            logPayload("SOAP request", messageContext.getRequest());
        }
        return true;
    }

    @Override
    public boolean handleResponse(MessageContext messageContext, Object endpoint) {
        if (loggingProperties.isEnabled()) {
            logPayload("SOAP response", messageContext.getResponse());
        }
        return true;
    }

    @Override
    public boolean handleFault(MessageContext messageContext, Object endpoint) {
        if (loggingProperties.isEnabled()) {
            logPayload("SOAP fault", messageContext.getResponse());
        }
        return true;
    }

    @Override
    public void afterCompletion(MessageContext messageContext, Object endpoint, Exception ex) {
        // no-op
    }

    private void logPayload(String label, WebServiceMessage message) {
        if (message == null) {
            return;
        }
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            message.writeTo(outputStream);
            String payload = outputStream.toString(StandardCharsets.UTF_8);
            if (loggingProperties.isMaskPayload()) {
                payload = logMasker.mask(payload);
            }
            log.info("{} payload={}", label, payload);
        } catch (Exception ex) {
            log.warn("Unable to log SOAP payload", ex);
        }
    }
}

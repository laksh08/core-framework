package com.enterprise.framework.service.exception;

import com.enterprise.framework.core.constants.FrameworkConstants;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Selects REST JSON/XML or SOAP fault response based on incoming Content-Type / Accept headers.
 */
@Component
public class TransportTypeResolver {

    public enum TransportType {
        REST_JSON,
        REST_XML,
        SOAP
    }

    public TransportType resolve(HttpServletRequest request) {
        String contentType = request.getContentType();
        String accept = request.getHeader("Accept");
        if (isSoap(contentType) || isSoap(accept)) {
            return TransportType.SOAP;
        }
        if (accept != null && accept.contains(MediaType.APPLICATION_XML_VALUE)) {
            return TransportType.REST_XML;
        }
        return TransportType.REST_JSON;
    }

    private boolean isSoap(String value) {
        if (!StringUtils.hasText(value)) {
            return false;
        }
        String lower = value.toLowerCase();
        return lower.contains(FrameworkConstants.CONTENT_TYPE_SOAP)
                || lower.contains(FrameworkConstants.CONTENT_TYPE_TEXT_XML)
                || lower.contains("soap+xml");
    }
}

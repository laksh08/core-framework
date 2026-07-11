package com.enterprise.framework.soap.fault;

import com.enterprise.framework.core.model.UnifiedErrorResponse;

/**
 * Standard SOAP fault representation used by the framework.
 */
public record StandardSoapFault(String faultCode, String faultString, UnifiedErrorResponse detail) {
}

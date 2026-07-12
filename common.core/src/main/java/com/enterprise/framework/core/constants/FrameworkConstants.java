package com.enterprise.framework.core.constants;

/**
 * Framework-wide constants.
 */
public final class FrameworkConstants {

    public static final String HEADER_CORRELATION_ID = "X-Correlation-Id";
    public static final String HEADER_API_VERSION = "X-API-Version";
    public static final String HEADER_MESSAGE_INTEGRITY = "X-Message-Integrity";
    public static final String HEADER_MESSAGE_INTEGRITY_ALGORITHM = "X-Message-Integrity-Algorithm";

    public static final String DEFAULT_API_VERSION = "v1";
    public static final String RETURN_CODE_PASS = "P";
    public static final String RETURN_CODE_FAIL = "F";

    public static final String CONTENT_TYPE_JSON = "application/json";
    public static final String CONTENT_TYPE_XML = "application/xml";
    public static final String CONTENT_TYPE_SOAP = "application/soap+xml";
    public static final String CONTENT_TYPE_TEXT_XML = "text/xml";

    public static final String CONFIG_PREFIX = "framework.core";

    private FrameworkConstants() {
    }
}

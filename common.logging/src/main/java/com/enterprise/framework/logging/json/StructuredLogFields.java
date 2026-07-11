package com.enterprise.framework.logging.json;

/**
 * Canonical JSON log field names used by the framework logging encoder.
 */
public final class StructuredLogFields {

    public static final String TIMESTAMP = "@timestamp";
    public static final String LEVEL = "level";
    public static final String LOGGER = "logger";
    public static final String MESSAGE = "message";
    public static final String THREAD = "thread";
    public static final String CORRELATION_ID = "correlationId";
    public static final String TRACE_ID = "traceId";
    public static final String SPAN_ID = "spanId";
    public static final String SERVICE_NAME = "serviceName";
    public static final String STACK_TRACE = "stack_trace";

    private StructuredLogFields() {
    }
}

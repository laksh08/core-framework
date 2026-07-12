package com.enterprise.framework.logging.mdc;

import org.slf4j.MDC;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;

/**
 * Facade over SLF4J MDC for framework-wide observability keys.
 */
public final class MdcManager {

    public static final String CORRELATION_ID = "correlationId";
    public static final String TRACE_ID = "traceId";
    public static final String SPAN_ID = "spanId";
    public static final String SERVICE_NAME = "serviceName";

    public void put(String key, String value) {
        if (key != null && value != null) {
            MDC.put(key, value);
        }
    }

    public Optional<String> get(String key) {
        return Optional.ofNullable(MDC.get(key));
    }

    public void remove(String key) {
        MDC.remove(key);
    }

    public void clear() {
        MDC.clear();
    }

    public Map<String, String> copyOfContextMap() {
        return MDC.getCopyOfContextMap();
    }

    public void setContextMap(Map<String, String> context) {
        if (context == null) {
            MDC.clear();
        } else {
            MDC.setContextMap(context);
        }
    }

    public <T> T callWithContext(Map<String, String> context, Callable<T> operation) throws Exception {
        Map<String, String> previous = copyOfContextMap();
        try {
            setContextMap(context);
            return operation.call();
        } finally {
            setContextMap(previous);
        }
    }

    public void runWithContext(Map<String, String> context, Runnable operation) {
        Map<String, String> previous = copyOfContextMap();
        try {
            setContextMap(context);
            operation.run();
        } finally {
            setContextMap(previous);
        }
    }
}

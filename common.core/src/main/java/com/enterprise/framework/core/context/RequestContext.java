package com.enterprise.framework.core.context;

import com.enterprise.framework.core.constants.FrameworkConstants;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Request-scoped context using {@link ScopedValue} for virtual-thread-safe propagation.
 */
public final class RequestContext {

    public static final ScopedValue<RequestContext> CURRENT = ScopedValue.newInstance();

    private final String correlationId;
    private final String apiVersion;
    private final Map<String, String> headers;

    private RequestContext(String correlationId, String apiVersion, Map<String, String> headers) {
        this.correlationId = correlationId;
        this.apiVersion = apiVersion == null ? FrameworkConstants.DEFAULT_API_VERSION : apiVersion;
        this.headers = Collections.unmodifiableMap(new HashMap<>(headers));
    }

    public static RequestContext of(String correlationId, String apiVersion, Map<String, String> headers) {
        return new RequestContext(correlationId, apiVersion, headers == null ? Map.of() : headers);
    }

    public static Optional<RequestContext> current() {
        return CURRENT.isBound() ? Optional.of(CURRENT.get()) : Optional.empty();
    }

    public static <T> T runWith(RequestContext context, java.util.concurrent.Callable<T> operation) throws Exception {
        return ScopedValue.where(CURRENT, context).call(operation::call);
    }

    public static void runWith(RequestContext context, Runnable operation) {
        ScopedValue.where(CURRENT, context).run(operation);
    }

    public String correlationId() {
        return correlationId;
    }

    public String apiVersion() {
        return apiVersion;
    }

    public Map<String, String> headers() {
        return headers;
    }

    public Optional<String> header(String name) {
        return Optional.ofNullable(headers.get(name));
    }
}

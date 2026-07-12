package com.enterprise.framework.service.serialization;

import com.enterprise.framework.core.context.RequestContext;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.databind.ser.PropertyWriter;
import com.fasterxml.jackson.databind.ser.impl.SimpleBeanPropertyFilter;
import com.fasterxml.jackson.databind.ser.impl.SimpleFilterProvider;

import java.io.IOException;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Set;

/**
 * Jackson filter that applies version-based field filtering.
 * When no version metadata is present on a field, the complete object is returned.
 */
public final class ApiVersionBeanFilter extends SimpleBeanPropertyFilter {

    public static final String FILTER_ID = "apiVersionFilter";

    @Override
    public void serializeAsField(
            Object pojo,
            JsonGenerator jgen,
            SerializerProvider provider,
            PropertyWriter writer
    ) throws Exception {
        ApiVersion since = writer.getAnnotation(ApiVersion.class);
        if (since == null) {
            writer.serializeAsField(pojo, jgen, provider);
            return;
        }
        String currentVersion = RequestContext.current()
                .map(RequestContext::apiVersion)
                .orElse("v1");
        if (isSupported(currentVersion, since.value())) {
            writer.serializeAsField(pojo, jgen, provider);
        }
    }

    private boolean isSupported(String current, String required) {
        return current.compareTo(required) >= 0;
    }

    public static SimpleFilterProvider provider() {
        return new SimpleFilterProvider()
                .addFilter(FILTER_ID, new ApiVersionBeanFilter())
                .setFailOnUnknownId(false);
    }

    @Target({ElementType.FIELD, ElementType.METHOD})
    @Retention(RetentionPolicy.RUNTIME)
    public @interface ApiVersion {
        String value();
    }

    /**
     * Class-level marker to enable version filtering.
     */
    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    public @interface VersionedResponse {
    }
}

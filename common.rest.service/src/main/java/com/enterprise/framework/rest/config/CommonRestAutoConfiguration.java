package com.enterprise.framework.rest.config;

import com.enterprise.framework.rest.exception.ContentTypeAwareExceptionResolver;
import com.enterprise.framework.rest.exception.GlobalRestExceptionHandler;
import com.enterprise.framework.rest.exception.TransportTypeResolver;
import com.enterprise.framework.rest.filter.RequestLoggingFilter;
import com.enterprise.framework.rest.openapi.OpenApiAutoConfiguration;
import com.enterprise.framework.rest.security.FrameworkOAuth2ResourceServerConfiguration;
import com.enterprise.framework.rest.serialization.FrameworkObjectMapperConfiguration;
import com.enterprise.framework.rest.serialization.FrameworkXmlMapperConfiguration;
import com.enterprise.framework.rest.serialization.UnifiedResponseSerializationCustomizer;
import com.enterprise.framework.rest.threading.VirtualThreadConfig;
import com.enterprise.framework.rest.versioning.ApiVersionInterceptor;
import com.enterprise.framework.rest.web.FrameworkWebMvcConfiguration;
import com.enterprise.framework.rest.web.HeaderInterceptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

/**
 * Provides CommonRestAutoConfiguration capabilities for the enterprise framework.
 */
@AutoConfiguration
@AutoConfigureAfter(name = {
        "com.enterprise.framework.core.config.CommonCoreAutoConfiguration",
        "com.enterprise.framework.service.config.CommonCoreServiceAutoConfiguration",
        "com.enterprise.framework.logging.config.CommonLoggingAutoConfiguration"
})
@AutoConfigureBefore(SecurityAutoConfiguration.class)
@EnableConfigurationProperties(RestProperties.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@Import({
        FrameworkObjectMapperConfiguration.class,
        FrameworkXmlMapperConfiguration.class,
        GlobalRestExceptionHandler.class,
        ContentTypeAwareExceptionResolver.class,
        TransportTypeResolver.class,
        HeaderInterceptor.class,
        ApiVersionInterceptor.class,
        FrameworkWebMvcConfiguration.class,
        VirtualThreadConfig.class,
        OpenApiAutoConfiguration.class,
        FrameworkOAuth2ResourceServerConfiguration.class,
        RequestLoggingFilter.class
})
public class CommonRestAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public com.enterprise.framework.rest.serialization.UnifiedResponseSerializationCustomizer unifiedResponseSerializationCustomizer() {
        return new com.enterprise.framework.rest.serialization.UnifiedResponseSerializationCustomizer();
    }
}

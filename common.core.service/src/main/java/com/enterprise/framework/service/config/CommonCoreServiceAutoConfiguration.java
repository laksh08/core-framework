package com.enterprise.framework.service.config;

import com.enterprise.framework.service.aspect.BaseServiceValidationAspect;
import com.enterprise.framework.service.client.FrameworkRestClientConfiguration;
import com.enterprise.framework.service.client.FrameworkWebClientConfiguration;
import com.enterprise.framework.service.exception.ContentTypeAwareExceptionResolver;
import com.enterprise.framework.service.exception.GlobalRestExceptionHandler;
import com.enterprise.framework.service.exception.GlobalSoapExceptionHandler;
import com.enterprise.framework.service.serialization.FrameworkObjectMapperConfiguration;
import com.enterprise.framework.service.serialization.FrameworkXmlMapperConfiguration;
import com.enterprise.framework.service.serialization.UnifiedResponseSerializationCustomizer;
import com.enterprise.framework.service.versioning.ApiVersionInterceptor;
import com.enterprise.framework.service.web.HeaderInterceptor;
import com.enterprise.framework.service.web.FrameworkWebMvcConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@AutoConfigureAfter(name = "com.enterprise.framework.core.config.CommonCoreAutoConfiguration")
@EnableConfigurationProperties(ServiceProperties.class)
@Import({
        BaseServiceValidationAspect.class,
        FrameworkObjectMapperConfiguration.class,
        FrameworkXmlMapperConfiguration.class,
        FrameworkRestClientConfiguration.class,
        FrameworkWebClientConfiguration.class,
        GlobalRestExceptionHandler.class,
        GlobalSoapExceptionHandler.class,
        ContentTypeAwareExceptionResolver.class,
        UnifiedResponseSerializationCustomizer.class,
        FrameworkWebMvcConfiguration.class
})
@ConditionalOnWebApplication
public class CommonCoreServiceAutoConfiguration {
}

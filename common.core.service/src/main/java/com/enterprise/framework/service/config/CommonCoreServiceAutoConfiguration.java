package com.enterprise.framework.service.config;

import com.enterprise.framework.service.aspect.BaseServiceValidationAspect;
import com.enterprise.framework.service.client.FrameworkRestClientConfiguration;
import com.enterprise.framework.service.client.FrameworkWebClientConfiguration;
import com.enterprise.framework.service.integrity.MessageIntegrityVerifier;
import com.enterprise.framework.service.validation.CorrelationIdValidator;
import com.enterprise.framework.service.validation.HeaderValidator;
import com.enterprise.framework.service.validation.MessageIntegrityValidator;
import com.enterprise.framework.service.validation.RequestValidator;
import jakarta.validation.Validator;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

/**
 * Auto-configuration for domain service beans, validation, integrity, and outbound clients.
 */
@AutoConfiguration
@AutoConfigureAfter(name = {
        "com.enterprise.framework.core.config.CommonCoreAutoConfiguration",
        "com.enterprise.framework.logging.config.CommonLoggingAutoConfiguration"
})
@EnableConfigurationProperties(ServiceProperties.class)
@Import({
        BaseServiceValidationAspect.class,
        FrameworkRestClientConfiguration.class,
        FrameworkWebClientConfiguration.class
})
public class CommonCoreServiceAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public HeaderValidator headerValidator(ServiceProperties serviceProperties) {
        return new HeaderValidator(serviceProperties);
    }

    @Bean
    @ConditionalOnMissingBean
    public RequestValidator requestValidator(Validator validator, ServiceProperties serviceProperties) {
        return new RequestValidator(validator, serviceProperties);
    }

    @Bean
    @ConditionalOnMissingBean
    public MessageIntegrityVerifier messageIntegrityVerifier(ServiceProperties serviceProperties) {
        return new MessageIntegrityVerifier(serviceProperties);
    }

    @Bean
    @ConditionalOnMissingBean
    public CorrelationIdValidator correlationIdValidator(HeaderValidator headerValidator) {
        return new CorrelationIdValidator(headerValidator);
    }

    @Bean
    @ConditionalOnMissingBean
    public MessageIntegrityValidator messageIntegrityValidator(
            HeaderValidator headerValidator,
            MessageIntegrityVerifier messageIntegrityVerifier,
            ServiceProperties serviceProperties
    ) {
        return new MessageIntegrityValidator(headerValidator, messageIntegrityVerifier, serviceProperties);
    }
}

package com.enterprise.framework.logging.config;

import com.enterprise.framework.logging.correlation.CorrelationIdContributor;
import com.enterprise.framework.logging.correlation.CorrelationIdContext;
import com.enterprise.framework.logging.correlation.CorrelationIdFilter;
import com.enterprise.framework.logging.correlation.NoOpCorrelationIdContributor;
import com.enterprise.framework.logging.correlation.TracingMdcContributor;
import com.enterprise.framework.logging.masking.LogMaskingConverter;
import com.enterprise.framework.logging.masking.LogMasker;
import com.enterprise.framework.logging.masking.SensitiveFieldMasker;
import com.enterprise.framework.logging.mdc.MdcManager;
import io.micrometer.tracing.Tracer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides CommonLoggingAutoConfiguration capabilities for the enterprise framework.
 */
@AutoConfiguration
@AutoConfigureAfter(name = "com.enterprise.framework.core.config.CommonCoreAutoConfiguration")
@EnableConfigurationProperties(LoggingProperties.class)
@ConditionalOnProperty(prefix = LoggingProperties.CONFIG_PREFIX, name = "enabled", havingValue = "true", matchIfMissing = true)
public class CommonLoggingAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public MdcManager mdcManager() {
        return new MdcManager();
    }

    @Bean
    @ConditionalOnMissingBean
    public CorrelationIdContext correlationIdContext(MdcManager mdcManager) {
        return new CorrelationIdContext(mdcManager);
    }

    @Bean
    @ConditionalOnMissingBean(LogMasker.class)
    public SensitiveFieldMasker sensitiveFieldMasker(LoggingProperties properties) {
        SensitiveFieldMasker masker = new SensitiveFieldMasker(properties);
        LogMaskingConverter.registerMasker(masker);
        return masker;
    }

    @Bean
    @ConditionalOnMissingBean
    public CorrelationIdContributor noOpCorrelationIdContributor() {
        return new NoOpCorrelationIdContributor();
    }

    @Bean
    @ConditionalOnClass(Tracer.class)
    @ConditionalOnBean(Tracer.class)
    @ConditionalOnMissingBean(name = "tracingMdcContributor")
    public CorrelationIdContributor tracingMdcContributor(
            ObjectProvider<Tracer> tracerProvider,
            LoggingProperties properties
    ) {
        Tracer tracer = tracerProvider.getIfAvailable();
        if (tracer == null) {
            return new NoOpCorrelationIdContributor();
        }
        return new TracingMdcContributor(tracer, properties);
    }

    @Bean
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    @ConditionalOnMissingBean(name = "correlationIdFilterRegistration")
    public FilterRegistrationBean<CorrelationIdFilter> correlationIdFilterRegistration(
            LoggingProperties properties,
            MdcManager mdcManager,
            List<CorrelationIdContributor> contributors,
            ObjectProvider<Tracer> tracerProvider
    ) {
        List<CorrelationIdContributor> effective = new ArrayList<>(contributors);
        FilterRegistrationBean<CorrelationIdFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new CorrelationIdFilter(
                properties,
                mdcManager,
                effective,
                tracerProvider.getIfAvailable()
        ));
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        registration.setName("frameworkCorrelationIdFilter");
        return registration;
    }
}

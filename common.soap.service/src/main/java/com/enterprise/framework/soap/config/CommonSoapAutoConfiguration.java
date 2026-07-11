package com.enterprise.framework.soap.config;

import com.enterprise.framework.logging.config.LoggingProperties;
import com.enterprise.framework.logging.mdc.MdcManager;
import com.enterprise.framework.logging.masking.LogMasker;
import com.enterprise.framework.soap.client.SoapClientFactory;
import com.enterprise.framework.soap.client.SoapClientProperties;
import com.enterprise.framework.soap.fault.DefaultSoapFaultMapper;
import com.enterprise.framework.soap.fault.SoapFaultBuilder;
import com.enterprise.framework.soap.fault.SoapFaultHandler;
import com.enterprise.framework.soap.fault.SoapFaultMapper;
import com.enterprise.framework.soap.interceptor.CorrelationIdSoapInterceptor;
import com.enterprise.framework.soap.interceptor.PayloadLoggingInterceptor;
import com.enterprise.framework.soap.interceptor.PayloadPrefixInterceptor;
import com.enterprise.framework.soap.jaxb.JaxbConfiguration;
import com.enterprise.framework.soap.wsdl.WsdlPublicationConfig;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.ws.config.annotation.EnableWs;

/**
 * Provides CommonSoapAutoConfiguration capabilities for the enterprise framework.
 */
@AutoConfiguration
@AutoConfigureAfter(name = {
        "com.enterprise.framework.core.config.CommonCoreAutoConfiguration",
        "com.enterprise.framework.service.config.CommonCoreServiceAutoConfiguration",
        "com.enterprise.framework.logging.config.CommonLoggingAutoConfiguration"
})
@EnableWs
@EnableConfigurationProperties({SoapProperties.class, SoapClientProperties.class})
@ConditionalOnProperty(prefix = SoapProperties.CONFIG_PREFIX, name = "enabled", havingValue = "true", matchIfMissing = true)
@Import({JaxbConfiguration.class, WsdlPublicationConfig.class, SoapWebServiceConfiguration.class})
public class CommonSoapAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public SoapFaultMapper soapFaultMapper() {
        return new DefaultSoapFaultMapper();
    }

    @Bean
    @ConditionalOnMissingBean
    public SoapFaultBuilder soapFaultBuilder(XmlMapper xmlMapper) {
        return new SoapFaultBuilder(xmlMapper);
    }

    @Bean
    @ConditionalOnMissingBean
    public SoapFaultHandler soapFaultHandler(SoapFaultMapper mapper, SoapFaultBuilder builder) {
        return new SoapFaultHandler(mapper, builder);
    }

    @Bean
    @ConditionalOnMissingBean
    public XmlMapper soapXmlMapper() {
        return XmlMapper.builder().build();
    }

    @Bean
    @ConditionalOnMissingBean
    public SoapClientFactory soapClientFactory(
            org.springframework.oxm.jaxb.Jaxb2Marshaller marshaller,
            SoapClientProperties clientProperties
    ) {
        return new SoapClientFactory(marshaller, clientProperties);
    }

    @Bean
    public CorrelationIdSoapInterceptor correlationIdSoapInterceptor(
            LoggingProperties loggingProperties,
            MdcManager mdcManager
    ) {
        return new CorrelationIdSoapInterceptor(loggingProperties, mdcManager);
    }

    @Bean
    public PayloadLoggingInterceptor payloadLoggingInterceptor(SoapProperties properties, LogMasker logMasker) {
        return new PayloadLoggingInterceptor(properties, logMasker);
    }

    @Bean
    public PayloadPrefixInterceptor payloadPrefixInterceptor(SoapProperties properties) {
        return new PayloadPrefixInterceptor(properties);
    }
}

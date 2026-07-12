package com.enterprise.framework.soap.config;

import com.enterprise.framework.soap.interceptor.CorrelationIdSoapInterceptor;
import com.enterprise.framework.soap.interceptor.PayloadLoggingInterceptor;
import com.enterprise.framework.soap.interceptor.PayloadPrefixInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.ws.config.annotation.WsConfigurer;
import org.springframework.ws.server.EndpointInterceptor;

import java.util.List;

/**
 * Provides SoapWebServiceConfiguration capabilities for the enterprise framework.
 */
@Configuration
public class SoapWebServiceConfiguration implements WsConfigurer {

    private final CorrelationIdSoapInterceptor correlationIdSoapInterceptor;
    private final PayloadLoggingInterceptor payloadLoggingInterceptor;
    private final PayloadPrefixInterceptor payloadPrefixInterceptor;

    public SoapWebServiceConfiguration(
            CorrelationIdSoapInterceptor correlationIdSoapInterceptor,
            PayloadLoggingInterceptor payloadLoggingInterceptor,
            PayloadPrefixInterceptor payloadPrefixInterceptor
    ) {
        this.correlationIdSoapInterceptor = correlationIdSoapInterceptor;
        this.payloadLoggingInterceptor = payloadLoggingInterceptor;
        this.payloadPrefixInterceptor = payloadPrefixInterceptor;
    }

    @Override
    public void addInterceptors(List<EndpointInterceptor> interceptors) {
        interceptors.add(correlationIdSoapInterceptor);
        interceptors.add(payloadLoggingInterceptor);
        interceptors.add(payloadPrefixInterceptor);
    }
}

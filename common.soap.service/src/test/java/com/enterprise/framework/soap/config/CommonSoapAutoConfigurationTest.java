package com.enterprise.framework.soap.config;

import com.enterprise.framework.soap.fault.DefaultSoapFaultMapper;
import com.enterprise.framework.soap.fault.SoapFaultMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CommonSoapAutoConfigurationTest {

    @Test
    void defaultSoapFaultMapperIsAvailable() {
        SoapFaultMapper mapper = new DefaultSoapFaultMapper();
        assertThat(mapper).isNotNull();
        assertThat(mapper.map(new RuntimeException("x")).faultCode()).isEqualTo("SA-500");
    }
}

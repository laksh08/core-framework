package com.enterprise.framework.soap.fault;

import com.enterprise.framework.core.exception.BusinessException;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SoapFaultBuilderTest {

    @Test
    void buildsSoapFaultEnvelope() {
        SoapFaultBuilder builder = new SoapFaultBuilder(XmlMapper.builder().build());
        String xml = builder.toSoapFaultXml(new BusinessException("business rule violated"), new DefaultSoapFaultMapper());
        assertThat(xml).contains("soapenv:Fault").contains("faultcode").contains("faultstring");
    }
}

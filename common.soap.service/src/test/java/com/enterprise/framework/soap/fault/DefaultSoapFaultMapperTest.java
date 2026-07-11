package com.enterprise.framework.soap.fault;

import com.enterprise.framework.core.exception.ValidationException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DefaultSoapFaultMapperTest {

    @Test
    void mapsValidationException() {
        DefaultSoapFaultMapper mapper = new DefaultSoapFaultMapper();
        StandardSoapFault fault = mapper.map(new ValidationException("invalid"));
        assertThat(fault.faultString()).contains("invalid");
        assertThat(fault.detail().returnStatus().returnCode()).isEqualTo("F");
    }
}

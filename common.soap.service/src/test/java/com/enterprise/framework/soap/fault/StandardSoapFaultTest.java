package com.enterprise.framework.soap.fault;

import com.enterprise.framework.core.model.UnifiedErrorResponse;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link StandardSoapFault}.
 */
class StandardSoapFaultTest {

    @Test
    void carriesFaultMetadata() {
        StandardSoapFault fault = new StandardSoapFault("SERVER", "failure", UnifiedErrorResponse.success());
        assertThat(fault.faultCode()).isEqualTo("SERVER");
        assertThat(fault.faultString()).isEqualTo("failure");
        assertThat(fault.detail()).isNotNull();
    }
}

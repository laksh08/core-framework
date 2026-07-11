package com.enterprise.samples.soap.endpoint;

import com.enterprise.framework.soap.generated.demo.GetAccountRequestType;
import com.enterprise.framework.soap.generated.demo.GetAccountResponseType;
import com.enterprise.samples.soap.SampleSoapApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for the sample SOAP account endpoint wiring.
 */
@SpringBootTest(classes = SampleSoapApplication.class)
class AccountEndpointSoapIT {

    @Autowired
    private AccountEndpoint accountEndpoint;

    @Test
    void returnsAccountForValidRequest() {
        GetAccountRequestType request = new GetAccountRequestType();
        request.setAccountId("A-100");

        GetAccountResponseType response = accountEndpoint.getAccount(request);
        assertThat(response.getStatus()).isEqualTo("ACTIVE");
        assertThat(response.getAccountId()).isEqualTo("A-100");
    }
}

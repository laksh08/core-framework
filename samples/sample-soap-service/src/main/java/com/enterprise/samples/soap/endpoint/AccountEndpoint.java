package com.enterprise.samples.soap.endpoint;

import com.enterprise.framework.soap.generated.demo.GetAccountRequestType;
import com.enterprise.framework.soap.generated.demo.GetAccountResponseType;
import com.enterprise.samples.soap.service.AccountService;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

/**
 * SOAP endpoint for account lookup operations.
 */
@Endpoint
public class AccountEndpoint {

    private static final String NAMESPACE = "http://enterprise.example.com/soap/demo";

    private final AccountService accountService;

    /**
     * Creates the endpoint with required services.
     *
     * @param accountService account domain service
     */
    public AccountEndpoint(AccountService accountService) {
        this.accountService = accountService;
    }

    /**
     * Handles account lookup requests.
     *
     * @param request account request payload
     * @return account response payload
     */
    @PayloadRoot(namespace = NAMESPACE, localPart = "GetAccountRequest")
    @ResponsePayload
    public GetAccountResponseType getAccount(@RequestPayload GetAccountRequestType request) {
        return accountService.lookup(request.getAccountId());
    }
}

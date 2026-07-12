package com.enterprise.samples.soap.service;

import com.enterprise.framework.core.annotation.BaseService;
import com.enterprise.framework.core.exception.BusinessException;
import com.enterprise.framework.soap.generated.demo.GetAccountResponseType;
import com.enterprise.framework.soap.generated.demo.ObjectFactory;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Domain service providing account lookup for the SOAP sample.
 */
@Service
@BaseService
public class AccountService {

    private final ObjectFactory objectFactory = new ObjectFactory();
    private final Map<String, String> accounts = Map.of(
            "A-100", "ACTIVE",
            "A-200", "SUSPENDED"
    );

    /**
     * Looks up an account status by identifier.
     *
     * @param accountId account identifier
     * @return SOAP response payload
     */
    public GetAccountResponseType lookup(String accountId) {
        String status = accounts.get(accountId);
        if (status == null) {
            throw new BusinessException("Account not found: " + accountId);
        }
        GetAccountResponseType response = objectFactory.createGetAccountResponseType();
        response.setAccountId(accountId);
        response.setStatus(status);
        return response;
    }
}

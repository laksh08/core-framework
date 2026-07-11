package com.enterprise.samples.provider.service;

import com.enterprise.framework.core.annotation.BaseService;
import com.enterprise.framework.core.model.ServiceResult;
import com.enterprise.samples.provider.client.CreditProviderClient;
import com.enterprise.samples.provider.client.ProviderCreditResponse;
import org.springframework.stereotype.Service;

/**
 * Domain service orchestrating provider integration.
 */
@Service
@BaseService
public class CreditEnrichmentService {

    private final CreditProviderClient creditProviderClient;

    /**
     * Creates the enrichment service.
     *
     * @param creditProviderClient outbound provider client
     */
    public CreditEnrichmentService(CreditProviderClient creditProviderClient) {
        this.creditProviderClient = creditProviderClient;
    }

    /**
     * Enriches a customer record with provider credit data.
     *
     * @param customerId customer identifier
     * @return credit response from provider
     */
    public ServiceResult<ProviderCreditResponse> enrich(String customerId) {
        return ServiceResult.success(creditProviderClient.fetchScore(customerId));
    }
}

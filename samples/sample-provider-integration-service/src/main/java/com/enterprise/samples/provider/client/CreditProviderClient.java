package com.enterprise.samples.provider.client;

import com.enterprise.framework.core.annotation.BaseProviderService;
import com.enterprise.framework.core.exception.ProviderException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * Outbound REST client for the external credit score provider.
 */
@Service
@BaseProviderService
public class CreditProviderClient {

    private final RestClient restClient;
    private final String baseUrl;

    /**
     * Creates the provider client.
     *
     * @param restClient framework REST client
     * @param baseUrl    provider base URL from configuration
     */
    public CreditProviderClient(RestClient restClient, @Value("${provider.credit.base-url}") String baseUrl) {
        this.restClient = restClient;
        this.baseUrl = baseUrl;
    }

    /**
     * Fetches a credit score for the given customer.
     *
     * @param customerId customer identifier
     * @return provider credit response
     */
    public ProviderCreditResponse fetchScore(String customerId) {
        try {
            return restClient.get()
                    .uri(baseUrl + "/credit/{customerId}", customerId)
                    .retrieve()
                    .body(ProviderCreditResponse.class);
        } catch (Exception ex) {
            throw new ProviderException("Provider call failed for customer " + customerId, ex);
        }
    }
}

package com.enterprise.samples.provider.api;

import com.enterprise.framework.core.annotation.BaseRestEndpoint;
import com.enterprise.framework.core.model.ServiceResult;
import com.enterprise.samples.provider.client.ProviderCreditResponse;
import com.enterprise.samples.provider.service.CreditEnrichmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API exposing provider enrichment operations.
 */
@RestController
@RequestMapping("/api/v1/credit")
@BaseRestEndpoint
public class CreditController {

    private final CreditEnrichmentService creditEnrichmentService;

    /**
     * Creates the controller.
     *
     * @param creditEnrichmentService enrichment domain service
     */
    public CreditController(CreditEnrichmentService creditEnrichmentService) {
        this.creditEnrichmentService = creditEnrichmentService;
    }

    /**
     * Returns enriched credit data for a customer.
     *
     * @param customerId customer identifier
     * @return provider credit response
     */
    @GetMapping("/{customerId}")
    public ResponseEntity<ProviderCreditResponse> getCredit(@PathVariable String customerId) {
        ServiceResult<ProviderCreditResponse> result = creditEnrichmentService.enrich(customerId);
        return ResponseEntity.ok(result.getData());
    }
}

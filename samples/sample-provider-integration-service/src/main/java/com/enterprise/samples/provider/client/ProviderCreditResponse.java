package com.enterprise.samples.provider.client;

/**
 * Response payload from the external credit provider.
 *
 * @param score credit score value
 * @param rating rating label
 */
public record ProviderCreditResponse(int score, String rating) {
}

package com.enterprise.samples.provider.client;

import com.enterprise.framework.core.exception.ProviderException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * WireMock-based integration tests for {@link CreditProviderClient}.
 */
class CreditProviderClientWireMockTest {

    private WireMockServer wireMockServer;
    private CreditProviderClient client;

    @BeforeEach
    void setUp() {
        wireMockServer = new WireMockServer(0);
        wireMockServer.start();
        WireMock.configureFor("localhost", wireMockServer.port());
        RestClient restClient = RestClient.builder().build();
        client = new CreditProviderClient(restClient, "http://localhost:" + wireMockServer.port());
    }

    @AfterEach
    void tearDown() {
        wireMockServer.stop();
    }

    @Test
    void fetchesCreditScoreFromProvider() {
        wireMockServer.stubFor(get(urlEqualTo("/credit/C-42"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"score\":750,\"rating\":\"GOOD\"}")));

        ProviderCreditResponse response = client.fetchScore("C-42");
        assertThat(response.score()).isEqualTo(750);
        assertThat(response.rating()).isEqualTo("GOOD");
    }

    @Test
    void wrapsProviderFailures() {
        wireMockServer.stubFor(get(urlEqualTo("/credit/C-99"))
                .willReturn(aResponse().withStatus(500)));
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> client.fetchScore("C-99"))
                .isInstanceOf(ProviderException.class);
    }
}

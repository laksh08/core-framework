package com.enterprise.framework.service.exception;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class TransportTypeResolverTest {

    private final TransportTypeResolver resolver = new TransportTypeResolver();

    @Test
    void resolvesSoapFromContentType() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContentType("application/soap+xml");

        assertThat(resolver.resolve(request)).isEqualTo(TransportTypeResolver.TransportType.SOAP);
    }

    @Test
    void resolvesJsonByDefault() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Accept", "application/json");

        assertThat(resolver.resolve(request)).isEqualTo(TransportTypeResolver.TransportType.REST_JSON);
    }

    @Test
    void resolvesXmlFromAcceptHeader() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Accept", "application/xml");

        assertThat(resolver.resolve(request)).isEqualTo(TransportTypeResolver.TransportType.REST_XML);
    }
}

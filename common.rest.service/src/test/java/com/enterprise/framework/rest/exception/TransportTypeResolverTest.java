package com.enterprise.framework.rest.exception;

import com.enterprise.framework.core.constants.FrameworkConstants;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class TransportTypeResolverTest {

    private final TransportTypeResolver resolver = new TransportTypeResolver();

    @Test
    void resolvesSoapFromContentType() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContentType(FrameworkConstants.CONTENT_TYPE_SOAP);
        assertThat(resolver.resolve(request)).isEqualTo(TransportTypeResolver.TransportType.SOAP);
    }

    @Test
    void resolvesJsonByDefault() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Accept", MediaType.APPLICATION_JSON_VALUE);
        assertThat(resolver.resolve(request)).isEqualTo(TransportTypeResolver.TransportType.REST_JSON);
    }

    @Test
    void resolvesXmlFromAcceptHeader() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Accept", MediaType.APPLICATION_XML_VALUE);
        assertThat(resolver.resolve(request)).isEqualTo(TransportTypeResolver.TransportType.REST_XML);
    }
}

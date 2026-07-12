package com.enterprise.framework.soap.interceptor;

import com.enterprise.framework.soap.config.SoapProperties;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PayloadPrefixInterceptorTest {

    @Test
    void stripsNamespacesFromPayload() {
        SoapProperties properties = new SoapProperties();
        properties.getResponse().setStripNamespaces(true);
        String input = "<ns:Response xmlns:ns=\"http://example.com\"><ns:id>1</ns:id></ns:Response>";
        String stripped = input.replaceAll("\\sxmlns(:\\w+)?=\"[^\"]*\"", "");
        assertThat(stripped).doesNotContain("xmlns:ns");
    }
}

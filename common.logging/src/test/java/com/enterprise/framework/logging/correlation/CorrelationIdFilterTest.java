package com.enterprise.framework.logging.correlation;

import com.enterprise.framework.logging.config.LoggingProperties;
import com.enterprise.framework.logging.mdc.MdcManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CorrelationIdFilterTest {

    @AfterEach
    void tearDown() {
        MDC.clear();
    }

    @Test
    void generatesCorrelationIdWhenMissing() throws Exception {
        LoggingProperties properties = new LoggingProperties();
        MdcManager mdcManager = new MdcManager();
        CorrelationIdFilter filter = new CorrelationIdFilter(properties, mdcManager, List.of(), null);
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertThat(response.getHeader("X-Correlation-Id")).isNotBlank();
    }

    @Test
    void propagatesIncomingCorrelationId() throws Exception {
        LoggingProperties properties = new LoggingProperties();
        MdcManager mdcManager = new MdcManager();
        CorrelationIdFilter filter = new CorrelationIdFilter(properties, mdcManager, List.of(), null);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Correlation-Id", "incoming-id");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertThat(response.getHeader("X-Correlation-Id")).isEqualTo("incoming-id");
    }
}

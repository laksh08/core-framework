package com.enterprise.framework.logging.correlation;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThatCode;

/**
 * Unit tests for {@link NoOpCorrelationIdContributor}.
 */
class NoOpCorrelationIdContributorTest {

    @Test
    void contributesWithoutFailure() {
        NoOpCorrelationIdContributor contributor = new NoOpCorrelationIdContributor();
        Map<String, String> target = new HashMap<>();
        assertThatCode(() -> contributor.contribute(target)).doesNotThrowAnyException();
    }
}

package com.enterprise.framework.benchmark;

import com.enterprise.framework.service.config.ServiceProperties;
import com.enterprise.framework.service.validation.HeaderValidator;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;

import java.util.Map;
import java.util.UUID;

/**
 * JMH benchmark for {@link HeaderValidator} correlation id resolution.
 */
@BenchmarkMode(Mode.AverageTime)
@State(Scope.Benchmark)
public class HeaderValidatorBenchmark {

    private HeaderValidator headerValidator;
    private Map<String, String> headers;

    /**
     * Initializes benchmark fixtures.
     */
    @Setup
    public void setUp() {
        ServiceProperties properties = new ServiceProperties();
        headerValidator = new HeaderValidator(properties);
        headers = Map.of("X-Correlation-Id", UUID.randomUUID().toString());
    }

    /**
     * Measures header context construction throughput.
     */
    @Benchmark
    public Object buildContext() {
        return headerValidator.buildContext(headers);
    }
}

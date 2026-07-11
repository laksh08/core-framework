package com.enterprise.framework.core.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link CommonCoreAutoConfiguration}.
 */
class CommonCoreAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(CommonCoreAutoConfiguration.class));

    @Test
    void loadsCoreProperties() {
        contextRunner.run(context -> assertThat(context).hasSingleBean(CoreProperties.class));
    }
}

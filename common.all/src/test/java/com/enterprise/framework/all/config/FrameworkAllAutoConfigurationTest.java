package com.enterprise.framework.all.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class FrameworkAllAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(FrameworkAllAutoConfiguration.class));

    @Test
    void loadsFrameworkAllAutoConfiguration() {
        contextRunner.run(context ->
                assertThat(context).hasSingleBean(FrameworkAllAutoConfiguration.class)
        );
    }
}

package com.enterprise.framework.logging.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class CommonLoggingAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(CommonLoggingAutoConfiguration.class));

    @Test
    void registersMdcManager() {
        contextRunner.run(context -> assertThat(context).hasSingleBean(com.enterprise.framework.logging.mdc.MdcManager.class));
    }
}

package com.enterprise.framework.service.config;

import com.enterprise.framework.service.aspect.BaseServiceValidationAspect;
import com.enterprise.framework.service.client.FrameworkRestClientConfiguration;
import com.enterprise.framework.service.client.FrameworkWebClientConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@AutoConfigureAfter(name = {
        "com.enterprise.framework.core.config.CommonCoreAutoConfiguration",
        "com.enterprise.framework.logging.config.CommonLoggingAutoConfiguration"
})
@EnableConfigurationProperties(ServiceProperties.class)
@Import({
        BaseServiceValidationAspect.class,
        FrameworkRestClientConfiguration.class,
        FrameworkWebClientConfiguration.class
})
public class CommonCoreServiceAutoConfiguration {
}

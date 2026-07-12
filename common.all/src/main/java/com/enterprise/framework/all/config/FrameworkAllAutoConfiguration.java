package com.enterprise.framework.all.config;

import com.enterprise.framework.core.config.CommonCoreAutoConfiguration;
import com.enterprise.framework.service.config.CommonCoreServiceAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Import;

/**
 * Aggregates all framework auto-configurations for one-line dependency inclusion.
 */
@AutoConfiguration
@Import({
        CommonCoreAutoConfiguration.class,
        CommonCoreServiceAutoConfiguration.class
})
public class FrameworkAllAutoConfiguration {
}

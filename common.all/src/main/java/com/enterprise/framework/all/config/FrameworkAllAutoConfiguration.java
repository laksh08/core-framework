package com.enterprise.framework.all.config;

import com.enterprise.framework.core.config.CommonCoreAutoConfiguration;
import com.enterprise.framework.logging.config.CommonLoggingAutoConfiguration;
import com.enterprise.framework.rest.config.CommonRestAutoConfiguration;
import com.enterprise.framework.service.config.CommonCoreServiceAutoConfiguration;
import com.enterprise.framework.soap.config.CommonSoapAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Import;

/**
 * Aggregates all framework auto-configurations for one-line dependency inclusion.
 */
@AutoConfiguration
@Import({
        CommonCoreAutoConfiguration.class,
        CommonLoggingAutoConfiguration.class,
        CommonCoreServiceAutoConfiguration.class,
        CommonRestAutoConfiguration.class,
        CommonSoapAutoConfiguration.class
})
public class FrameworkAllAutoConfiguration {
}

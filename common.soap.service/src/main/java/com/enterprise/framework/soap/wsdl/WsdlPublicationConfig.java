package com.enterprise.framework.soap.wsdl;

import com.enterprise.framework.soap.config.SoapProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Exposes demo WSDL resources from the classpath.
 */
@Configuration
@ConditionalOnProperty(prefix = SoapProperties.CONFIG_PREFIX + ".wsdl", name = "enabled", havingValue = "true", matchIfMissing = true)
public class WsdlPublicationConfig implements WebMvcConfigurer {

    private final SoapProperties properties;

    public WsdlPublicationConfig(SoapProperties properties) {
        this.properties = properties;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(properties.getWsdl().getLocation())
                .addResourceLocations(new ClassPathResource("wsdl/").getPath());
    }
}

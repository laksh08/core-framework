package com.enterprise.framework.rest.openapi;

import com.enterprise.framework.rest.config.RestProperties;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Provides OpenApiAutoConfiguration capabilities for the enterprise framework.
 */
@Configuration
@ConditionalOnClass(OpenAPI.class)
@ConditionalOnProperty(prefix = RestProperties.CONFIG_PREFIX + ".openapi", name = "enabled", havingValue = "true", matchIfMissing = true)
public class OpenApiAutoConfiguration {

    @Bean
    public OpenAPI frameworkOpenApi(RestProperties properties) {
        RestProperties.OpenApi openapi = properties.getOpenapi();
        return new OpenAPI()
                .info(new Info()
                        .title(openapi.getTitle())
                        .version(openapi.getVersion())
                        .description(openapi.getDescription()))
                .components(new Components().addSecuritySchemes("bearer-jwt",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearer-jwt"));
    }
}

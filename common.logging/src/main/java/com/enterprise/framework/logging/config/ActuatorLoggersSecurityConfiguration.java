package com.enterprise.framework.logging.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Restricts runtime log level changes via Actuator to administrators.
 */
@AutoConfiguration
@ConditionalOnClass(SecurityFilterChain.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnProperty(prefix = LoggingProperties.CONFIG_PREFIX + ".actuator", name = "restrict-loggers-endpoint", havingValue = "true", matchIfMissing = true)
public class ActuatorLoggersSecurityConfiguration {

    @Bean
    @Order(90)
    public SecurityFilterChain actuatorLoggersSecurityFilterChain(
            HttpSecurity http,
            LoggingProperties properties
    ) throws Exception {
        String role = properties.getActuator().getLoggersAdminRole();
        http.securityMatcher("/actuator/loggers", "/actuator/loggers/**")
                .authorizeHttpRequests(registry -> registry
                        .requestMatchers("/actuator/loggers", "/actuator/loggers/**")
                        .hasRole(role)
                        .anyRequest().denyAll())
                .csrf(csrf -> csrf.disable());
        return http.build();
    }
}

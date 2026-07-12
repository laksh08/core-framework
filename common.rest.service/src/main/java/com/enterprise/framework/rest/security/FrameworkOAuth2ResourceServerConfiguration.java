package com.enterprise.framework.rest.security;

import com.enterprise.framework.rest.config.RestProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.util.StringUtils;

import java.util.List;

@Configuration
@EnableMethodSecurity
@ConditionalOnProperty(prefix = RestProperties.CONFIG_PREFIX + ".security", name = "enabled", havingValue = "true", matchIfMissing = true)
public class FrameworkOAuth2ResourceServerConfiguration {

    @Bean
    @ConditionalOnProperty(prefix = RestProperties.CONFIG_PREFIX + ".security", name = "jwk-set-uri")
    public JwtDecoder jwtDecoder(RestProperties properties) {
        return NimbusJwtDecoder.withJwkSetUri(properties.getSecurity().getJwkSetUri()).build();
    }

    @Bean
    @ConditionalOnProperty(prefix = RestProperties.CONFIG_PREFIX + ".security", name = "issuer-uri")
    public JwtDecoder issuerJwtDecoder(RestProperties properties) {
        return NimbusJwtDecoder.withIssuerLocation(properties.getSecurity().getIssuerUri()).build();
    }

    @Bean
    public Converter<Jwt, AbstractAuthenticationToken> frameworkJwtAuthenticationConverter(RestProperties properties) {
        return new FrameworkJwtAuthenticationConverter(properties);
    }

    @Bean
    @Order(100)
    public SecurityFilterChain restSecurityFilterChain(
            HttpSecurity http,
            RestProperties properties,
            Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationConverter,
            List<RestSecurityConfigurer> customizers
    ) throws Exception {
        String[] permitAll = properties.getSecurity().getPermitAllPaths()
                .stream()
                .filter(StringUtils::hasText)
                .toArray(String[]::new);

        http.securityMatcher("/**")
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(registry -> {
                    registry.requestMatchers(permitAll).permitAll();
                    registry.anyRequest().authenticated();
                })
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)));

        for (RestSecurityConfigurer customizer : customizers) {
            customizer.configure(http);
        }
        return http.build();
    }
}

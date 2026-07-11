package com.enterprise.framework.rest.security;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;

/**
 * Extension point for customizing REST security filter chains.
 */
@FunctionalInterface
public interface RestSecurityConfigurer {

    void configure(HttpSecurity http) throws Exception;
}

package com.enterprise.samples.provider;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the sample provider integration microservice.
 */
@SpringBootApplication
public class SampleProviderIntegrationApplication {

    /**
     * Starts the Spring Boot application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(SampleProviderIntegrationApplication.class, args);
    }
}

package com.enterprise.samples.rest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the sample REST CRUD microservice.
 */
@SpringBootApplication
public class SampleRestCrudApplication {

    /**
     * Starts the Spring Boot application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(SampleRestCrudApplication.class, args);
    }
}

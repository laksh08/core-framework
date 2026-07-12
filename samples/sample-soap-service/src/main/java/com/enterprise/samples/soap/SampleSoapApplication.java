package com.enterprise.samples.soap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the sample SOAP microservice.
 */
@SpringBootApplication
public class SampleSoapApplication {

    /**
     * Starts the Spring Boot application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(SampleSoapApplication.class, args);
    }
}

package com.enterprise.samples.rest;

import com.enterprise.samples.rest.domain.Product;
import com.enterprise.samples.rest.repository.ProductRepository;
import com.enterprise.samples.support.DockerConditions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests using Testcontainers PostgreSQL for persistence verification.
 */
@SpringBootTest
@Testcontainers
@EnabledIf("com.enterprise.samples.support.DockerConditions#isAvailable")
class ProductRepositoryTestContainersIT {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("products")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void registerDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "update");
        registry.add("framework.rest.security.enabled", () -> "false");
    }

    @Autowired
    private ProductRepository productRepository;

    @Test
    void persistsProductInRealDatabase() {
        productRepository.deleteAll();
        Product saved = productRepository.save(new Product("Container Widget", "TC-001", 42.0));
        assertThat(saved.getId()).isNotNull();
        assertThat(productRepository.findAll()).hasSize(1);
    }
}

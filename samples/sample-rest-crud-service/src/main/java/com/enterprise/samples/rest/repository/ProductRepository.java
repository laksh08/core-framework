package com.enterprise.samples.rest.repository;

import com.enterprise.samples.rest.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data repository for {@link Product} entities.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {
}

package com.enterprise.samples.rest.service;

import com.enterprise.framework.core.annotation.BaseService;
import com.enterprise.framework.core.exception.BusinessException;
import com.enterprise.framework.core.exception.ValidationException;
import com.enterprise.framework.core.model.ServiceResult;
import com.enterprise.samples.rest.domain.Product;
import com.enterprise.samples.rest.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Domain service implementing product CRUD operations.
 */
@Service
@BaseService
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    /**
     * Creates the service with its repository dependency.
     *
     * @param productRepository product persistence gateway
     */
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Creates a new product.
     *
     * @param product product payload
     * @return created product
     */
    public ServiceResult<Product> create(Product product) {
        validate(product);
        return ServiceResult.success(productRepository.save(product));
    }

    /**
     * Returns all products.
     *
     * @return product list
     */
    @Transactional(readOnly = true)
    public ServiceResult<List<Product>> findAll() {
        return ServiceResult.success(productRepository.findAll());
    }

    /**
     * Returns a product by identifier.
     *
     * @param id product id
     * @return product result
     */
    @Transactional(readOnly = true)
    public ServiceResult<Product> findById(Long id) {
        return productRepository.findById(id)
                .map(ServiceResult::success)
                .orElseThrow(() -> new BusinessException("Product not found: " + id));
    }

    /**
     * Updates an existing product.
     *
     * @param id      product id
     * @param product updated fields
     * @return updated product
     */
    public ServiceResult<Product> update(Long id, Product product) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Product not found: " + id));
        validate(product);
        existing.setName(product.getName());
        existing.setSku(product.getSku());
        existing.setPrice(product.getPrice());
        return ServiceResult.success(productRepository.save(existing));
    }

    /**
     * Deletes a product by identifier.
     *
     * @param id product id
     * @return empty success result
     */
    public ServiceResult<Void> delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new BusinessException("Product not found: " + id);
        }
        productRepository.deleteById(id);
        return ServiceResult.success(null);
    }

    private void validate(Product product) {
        if (product == null || !StringUtils.hasText(product.getName())) {
            throw new ValidationException("Product name is required");
        }
        if (!StringUtils.hasText(product.getSku())) {
            throw new ValidationException("Product SKU is required");
        }
        if (product.getPrice() < 0) {
            throw new ValidationException("Product price must be non-negative");
        }
    }
}

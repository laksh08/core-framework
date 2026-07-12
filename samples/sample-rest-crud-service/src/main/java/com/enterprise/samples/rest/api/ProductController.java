package com.enterprise.samples.rest.api;

import com.enterprise.framework.core.annotation.BaseRestEndpoint;
import com.enterprise.framework.logging.correlation.CorrelationIdContext;
import com.enterprise.framework.rest.api.ApiResponse;
import com.enterprise.framework.rest.controller.BaseRestController;
import com.enterprise.samples.rest.domain.Product;
import com.enterprise.samples.rest.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing product CRUD endpoints.
 */
@RestController
@RequestMapping("/api/v1/products")
@BaseRestEndpoint
public class ProductController extends BaseRestController {

    private final ProductService productService;

    /**
     * Creates the controller with required dependencies.
     *
     * @param correlationIdContext correlation context accessor
     * @param productService       product domain service
     */
    public ProductController(CorrelationIdContext correlationIdContext, ProductService productService) {
        super(correlationIdContext);
        this.productService = productService;
    }

    /**
     * Lists all products.
     *
     * @return product collection
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Product>>> list() {
        return ok(productService.findAll());
    }

    /**
     * Returns a single product.
     *
     * @param id product identifier
     * @return product payload
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> get(@PathVariable Long id) {
        return ok(productService.findById(id));
    }

    /**
     * Creates a product.
     *
     * @param product request body
     * @return created product
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Product>> create(@RequestBody Product product) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.of(productService.create(product).getData(), correlationId())
        );
    }

    /**
     * Updates a product.
     *
     * @param id      product identifier
     * @param product request body
     * @return updated product
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> update(@PathVariable Long id, @RequestBody Product product) {
        return ok(productService.update(id, product));
    }

    /**
     * Deletes a product.
     *
     * @param id product identifier
     * @return empty response
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

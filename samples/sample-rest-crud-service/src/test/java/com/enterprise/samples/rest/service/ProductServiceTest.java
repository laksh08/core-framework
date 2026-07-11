package com.enterprise.samples.rest.service;

import com.enterprise.framework.core.exception.ValidationException;
import com.enterprise.samples.rest.domain.Product;
import com.enterprise.samples.rest.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link ProductService}.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository);
    }

    @Test
    void rejectsInvalidProduct() {
        assertThatThrownBy(() -> productService.create(new Product("", "X", 1)))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void createsValidProduct() {
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            p = new Product(p.getName(), p.getSku(), p.getPrice());
            return p;
        });
        productService.create(new Product("Phone", "P-1", 499));
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void updateRequiresExistingProduct() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productService.update(99L, new Product("X", "Y", 1)))
                .isInstanceOf(com.enterprise.framework.core.exception.BusinessException.class);
    }
}

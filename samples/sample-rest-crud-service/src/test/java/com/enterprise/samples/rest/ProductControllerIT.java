package com.enterprise.samples.rest;

import com.enterprise.samples.rest.api.ProductController;
import com.enterprise.samples.rest.domain.Product;
import com.enterprise.samples.rest.repository.ProductRepository;
import com.enterprise.samples.rest.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for the sample REST CRUD service.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void createsAndListsProducts() throws Exception {
        productRepository.deleteAll();
        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Widget","sku":"W-001","price":19.99}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Widget"));

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].sku").value("W-001"));
    }

    @Test
    void serviceLayerPersistsProduct() {
        ProductService service = new ProductService(productRepository);
        var result = service.create(new Product("Cable", "C-100", 9.5));
        assertThat(result.getData().getId()).isNotNull();
    }
}

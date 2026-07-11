package com.enterprise.samples.rest.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Product entity persisted by the sample REST CRUD service.
 */
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String sku;

    private double price;

    /**
     * Default constructor required by JPA.
     */
    public Product() {
    }

    /**
     * Creates a product with business fields.
     *
     * @param name  product name
     * @param sku   stock keeping unit
     * @param price unit price
     */
    public Product(String name, String sku, double price) {
        this.name = name;
        this.sku = sku;
        this.price = price;
    }

    /**
     * Returns the database identifier.
     *
     * @return product id
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the product name.
     *
     * @return product name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the product name.
     *
     * @param name product name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the stock keeping unit.
     *
     * @return SKU
     */
    public String getSku() {
        return sku;
    }

    /**
     * Sets the stock keeping unit.
     *
     * @param sku SKU
     */
    public void setSku(String sku) {
        this.sku = sku;
    }

    /**
     * Returns the unit price.
     *
     * @return price
     */
    public double getPrice() {
        return price;
    }

    /**
     * Sets the unit price.
     *
     * @param price unit price
     */
    public void setPrice(double price) {
        this.price = price;
    }
}

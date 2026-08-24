package com.erika.webdev2;

import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;

@Repository
public class ProductRepository {

    private final List<Product> products = Arrays.asList(
        new Product("Laptop", 45000),
        new Product("Mouse", 800),
        new Product("Keyboard", 1500),
        new Product("Monitor", 12000),
        new Product("Headset", 2500),
        new Product("Mouse Pad", 300),
        new Product("Airpods", 2000),
        new Product("Stylus", 1500),
        new Product("Printer", 8500)
    );

    public List<Product> findAll() {
        return products;
    }
}
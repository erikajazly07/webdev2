package com.erika.webdev2;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ShopProperties shopProperties;

    // Constructor Injection for both repository and configuration properties
    public ProductService(ProductRepository productRepository, ShopProperties shopProperties) {
        this.productRepository = productRepository;
        this.shopProperties = shopProperties;
    }

    public ShopProperties getShopProperties() {
        return shopProperties;
    }

    public List<Product> getProductsAbovePrice(double threshold) {
        return productRepository.findAll()
                .stream()
                .filter(product -> product.getPrice() > threshold)
                .collect(Collectors.toList());
    }
}
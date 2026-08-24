package com.erika.webdev2;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Webdev2Application implements CommandLineRunner {

    private final ProductService productService;

    public Webdev2Application(ProductService productService) {
        this.productService = productService;
    }

    public static void main(String[] args) {
        SpringApplication.run(Webdev2Application.class, args);
    }

    @Override
    public void run(String... args) {
        ShopProperties shop = productService.getShopProperties();
        
        System.out.println("==========================================");
        System.out.println("       PRODUCT REPORT");
        System.out.println("==========================================");
        System.out.println("Shop: " + shop.getName());
        System.out.println("Currency: " + shop.getCurrency());
        System.out.println();
        System.out.println("Products above " + shop.getCurrency() + " 5000:");
        System.out.println();

        productService.getProductsAbovePrice(5000).forEach(product -> 
            System.out.println(product.getName() + " - " + shop.getCurrency() + " " + (int)product.getPrice())
        );

        System.out.println("==========================================");
    }
}
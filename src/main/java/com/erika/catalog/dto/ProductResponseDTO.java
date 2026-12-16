package com.erika.catalog.dto;

import com.erika.catalog.model.ProductStatus;
import java.math.BigDecimal;

public class ProductResponseDTO {
    private Long id;
    private String name;
    private String sku;
    private BigDecimal price;
    private Integer stockQuantity;
    private ProductStatus status;
    private Long categoryId;
    private String categoryName;

    public ProductResponseDTO(Long id, String name, String sku, BigDecimal price,
                              Integer stockQuantity, ProductStatus status,
                              Long categoryId, String categoryName) {
        this.id = id;
        this.name = name;
        this.sku = sku;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.status = status;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getSku() { return sku; }
    public BigDecimal getPrice() { return price; }
    public Integer getStockQuantity() { return stockQuantity; }
    public ProductStatus getStatus() { return status; }
    public Long getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
}

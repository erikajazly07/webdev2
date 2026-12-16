package com.erika.catalog.dto;

public class CategoryResponseDTO {
    private Long id;
    private String name;
    private String description;
    private int productCount;

    public CategoryResponseDTO(Long id, String name, String description, int productCount) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.productCount = productCount;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getProductCount() { return productCount; }
}

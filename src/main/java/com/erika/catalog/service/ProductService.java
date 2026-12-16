package com.erika.catalog.service;

import com.erika.catalog.dto.ProductRequestDTO;
import com.erika.catalog.dto.ProductResponseDTO;
import com.erika.catalog.exception.ResourceNotFoundException;
import com.erika.catalog.model.Category;
import com.erika.catalog.model.Product;
import com.erika.catalog.model.ProductStatus;
import com.erika.catalog.repository.CategoryRepository;
import com.erika.catalog.repository.ProductRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    public static final int MAX_PAGE_SIZE = 20;

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public Page<ProductResponseDTO> getProducts(Long categoryId, Pageable pageable) {
        int cappedSize = Math.min(pageable.getPageSize(), MAX_PAGE_SIZE);
        Pageable cappedPageable = PageRequest.of(pageable.getPageNumber(), cappedSize, pageable.getSort());

        Page<Product> page;
        if (categoryId != null) {
            if (!categoryRepository.existsById(categoryId)) {
                throw new ResourceNotFoundException("Category not found with id: " + categoryId);
            }
            page = productRepository.findByCategoryId(categoryId, cappedPageable);
        } else {
            page = productRepository.findAll(cappedPageable);
        }
        return page.map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public ProductResponseDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return toDTO(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getProductsByStatus(ProductStatus status) {
        return productRepository.findProductsByStatus(status).stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional
    public ProductResponseDTO createProduct(ProductRequestDTO request) {
        String cleanSku = request.getSku().trim();
        if (productRepository.existsBySku(cleanSku)) {
            throw new DataIntegrityViolationException("Product with SKU '" + cleanSku + "' already exists");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        Product product = new Product();
        product.setName(request.getName().trim());
        product.setSku(cleanSku);
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setStatus(request.getStatus() != null ? request.getStatus() : ProductStatus.ACTIVE);
        product.setCategory(category);

        Product saved = productRepository.save(product);
        return toDTO(saved);
    }

    @Transactional
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        String cleanSku = request.getSku().trim();
        productRepository.findBySku(cleanSku)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DataIntegrityViolationException("Product with SKU '" + cleanSku + "' already exists");
                });

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        product.setName(request.getName().trim());
        product.setSku(cleanSku);
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setStatus(request.getStatus() != null ? request.getStatus() : ProductStatus.ACTIVE);
        product.setCategory(category);

        return toDTO(productRepository.save(product));
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        productRepository.delete(product);
    }

    private ProductResponseDTO toDTO(Product product) {
        Category category = product.getCategory();
        return new ProductResponseDTO(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getStatus(),
                category.getId(),
                category.getName()
        );
    }
}

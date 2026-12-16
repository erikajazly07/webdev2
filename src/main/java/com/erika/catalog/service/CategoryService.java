package com.erika.catalog.service;

import com.erika.catalog.dto.CategoryRequestDTO;
import com.erika.catalog.dto.CategoryResponseDTO;
import com.erika.catalog.exception.ResourceNotFoundException;
import com.erika.catalog.model.Category;
import com.erika.catalog.repository.CategoryRepository;
import com.erika.catalog.repository.ProductRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponseDTO getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        return toDTO(category);
    }

    @Transactional
    public CategoryResponseDTO createCategory(CategoryRequestDTO request) {
        String cleanName = request.getName().trim();
        if (categoryRepository.existsByNameIgnoreCase(cleanName)) {
            throw new DataIntegrityViolationException("Category with name '" + cleanName + "' already exists");
        }
        Category category = new Category(cleanName, request.getDescription());
        Category saved = categoryRepository.save(category);
        return toDTO(saved);
    }

    @Transactional
    public CategoryResponseDTO updateCategory(Long id, CategoryRequestDTO request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        String cleanName = request.getName().trim();
        categoryRepository.findByNameIgnoreCase(cleanName)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DataIntegrityViolationException("Category with name '" + cleanName + "' already exists");
                });

        category.setName(cleanName);
        category.setDescription(request.getDescription());
        return toDTO(categoryRepository.save(category));
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        long linkedProducts = productRepository.countByCategoryId(id);
        if (linkedProducts > 0) {
            throw new DataIntegrityViolationException(
                    "Cannot delete category '" + category.getName() + "' because it still has " + linkedProducts + " associated product(s)"
            );
        }
        categoryRepository.delete(category);
    }

    private CategoryResponseDTO toDTO(Category category) {
        int count = category.getProducts() != null ? category.getProducts().size() : 0;
        return new CategoryResponseDTO(
                category.getId(),
                category.getName(),
                category.getDescription(),
                count
        );
    }
}

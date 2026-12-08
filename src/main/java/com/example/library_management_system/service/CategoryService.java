package com.example.library_management_system.service;



import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.library_management_system.dto.NameRequest;
import com.example.library_management_system.dto.NameResponse;
import com.example.library_management_system.entity.Category;
import com.example.library_management_system.exception.DuplicateResourceException;
import com.example.library_management_system.repository.CategoryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional
    public NameResponse create(NameRequest request) {
        String name = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Category already exists: " + name);
        }
        Category category = new Category();
        category.setName(name);
        category = categoryRepository.save(category);
        return new NameResponse(category.getId(), category.getName());
    }

    @Transactional(readOnly = true)
    public List<NameResponse> findAll() {
        return categoryRepository.findAll().stream()
                .map(c -> new NameResponse(c.getId(), c.getName()))
                .toList();
    }
    
 // Update Category
    @Transactional
    public NameResponse update(Long id, NameRequest request) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));

        String name = request.name().trim();

        if (categoryRepository.existsByNameIgnoreCase(name)
                && !category.getName().equalsIgnoreCase(name)) {
            throw new DuplicateResourceException("Category already exists: " + name);
        }

        category.setName(name);

        category = categoryRepository.save(category);

        return new NameResponse(category.getId(), category.getName());
    }


    // Delete Category
    @Transactional
    public void delete(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));

        categoryRepository.delete(category);
    }
}

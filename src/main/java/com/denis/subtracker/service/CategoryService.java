package com.denis.subtracker.service;


import com.denis.subtracker.dto.CategoryResponse;
import com.denis.subtracker.dto.CreateCategoryRequest;
import com.denis.subtracker.entity.Category;
import com.denis.subtracker.entity.User;
import com.denis.subtracker.exception.DuplicateResourceException;
import com.denis.subtracker.exception.ResourceNotFoundException;
import com.denis.subtracker.repository.CategoryRepository;
import com.denis.subtracker.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    public CategoryService(CategoryRepository categoryRepository, UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;

    }
    @Transactional
    public CategoryResponse createCategory(CreateCategoryRequest request) {
        String normalizeName = request.name().trim();
        User user = userRepository.findById(request.userId()).orElseThrow(() -> new ResourceNotFoundException("User not found: " + request.userId()));
        if(categoryRepository.existsByUserIdAndNameIgnoreCase(request.userId(), normalizeName)){
            throw new DuplicateResourceException("Category with name " + normalizeName + " already exists for user " + normalizeName);
        }
        Category category = new Category(user, normalizeName, request.monthlyBudget());
        Category saved = categoryRepository.save(category);
        return toResponse(saved);
    }


    public List<CategoryResponse> getCategoriesByUserId(UUID id) {
        if(userRepository.findById(id).isPresent()) {
            return categoryRepository.findByUserId(id).stream().map(this::toResponse).toList();
        }else{
            throw new ResourceNotFoundException("User not found: " + id);
        }
    }

    @Transactional
    public void deleteCategory(UUID id) {
        if(!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Category not found: " + id);
        }
        categoryRepository.deleteById(id);
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getUser().getId(),
                category.getName(),
                category.getMonthlyBudgetLimit()
        );
    }
}

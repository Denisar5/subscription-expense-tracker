package com.denis.subtracker.repository;

import com.denis.subtracker.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
    List<Category> findByUserId(UUID userId);
    boolean existsByUserIdAndNameIgnoreCase(UUID userId, String name);
}

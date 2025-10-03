package com.example.expensemanager.repository;

import com.example.expensemanager.entity.Category;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryRepository extends TenantAwareRepository<Category, Long> {
    Optional<Category> findByName(String name);
}
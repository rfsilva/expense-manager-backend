package com.example.expensemanager.repository;

import com.example.expensemanager.entity.User;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends TenantAwareRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
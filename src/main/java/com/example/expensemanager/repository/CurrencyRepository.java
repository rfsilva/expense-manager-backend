package com.example.expensemanager.repository;

import com.example.expensemanager.entity.Currency;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CurrencyRepository extends TenantAwareRepository<Currency, Long> {
    Optional<Currency> findByCode(String code);
    Optional<Currency> findByIsDefaultTrue();
}
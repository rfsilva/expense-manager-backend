package com.example.expensemanager.repository;

import com.example.expensemanager.entity.Currency;
import com.example.expensemanager.entity.ExchangeRate;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExchangeRateRepository extends TenantAwareRepository<ExchangeRate, Long> {
    
    @Query("SELECT er FROM ExchangeRate er WHERE er.sourceCurrency = ?1 AND er.targetCurrency = ?2 AND er.rateDate = ?3")
    Optional<ExchangeRate> findBySourceCurrencyAndTargetCurrencyAndRateDate(
            Currency sourceCurrency, Currency targetCurrency, LocalDate rateDate);
    
    @Query("SELECT er FROM ExchangeRate er WHERE er.sourceCurrency = ?1 AND er.targetCurrency = ?2 AND er.rateDate <= ?3 ORDER BY er.rateDate DESC")
    List<ExchangeRate> findLatestExchangeRate(
            Currency sourceCurrency, Currency targetCurrency, LocalDate maxDate);
    
    @Query("SELECT er FROM ExchangeRate er WHERE er.rateDate = ?1")
    List<ExchangeRate> findByRateDate(LocalDate rateDate);
}
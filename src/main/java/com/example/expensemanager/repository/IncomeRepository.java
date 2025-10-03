package com.example.expensemanager.repository;

import com.example.expensemanager.entity.Income;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface IncomeRepository extends TenantAwareRepository<Income, Long> {
    List<Income> findByUserId(Long userId);
    List<Income> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT SUM(i.amount) FROM Income i WHERE i.user.id = ?1 AND i.tenantId = ?2")
    Double getTotalIncomeByUser(Long userId, String tenantId);
    
    @Query("SELECT SUM(i.amount) FROM Income i WHERE i.user.id = ?1 AND i.date BETWEEN ?2 AND ?3 AND i.tenantId = ?4")
    Double getTotalIncomeByUserAndDateRange(Long userId, LocalDate startDate, LocalDate endDate, String tenantId);
}
package com.example.expensemanager.repository;

import com.example.expensemanager.entity.Expense;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends TenantAwareRepository<Expense, Long> {
    List<Expense> findByUserId(Long userId);
    List<Expense> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate);
    List<Expense> findByCategoryId(Long categoryId);
    
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.user.id = ?1 AND e.tenantId = ?2")
    Double getTotalExpensesByUser(Long userId, String tenantId);
    
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.user.id = ?1 AND e.date BETWEEN ?2 AND ?3 AND e.tenantId = ?4")
    Double getTotalExpensesByUserAndDateRange(Long userId, LocalDate startDate, LocalDate endDate, String tenantId);
}
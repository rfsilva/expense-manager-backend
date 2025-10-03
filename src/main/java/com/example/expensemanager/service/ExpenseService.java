package com.example.expensemanager.service;

import com.example.expensemanager.dto.ExpenseDto;
import com.example.expensemanager.entity.Category;
import com.example.expensemanager.entity.Currency;
import com.example.expensemanager.entity.Expense;
import com.example.expensemanager.entity.User;
import com.example.expensemanager.exception.ResourceNotFoundException;
import com.example.expensemanager.repository.CategoryRepository;
import com.example.expensemanager.repository.ExpenseRepository;
import com.example.expensemanager.repository.UserRepository;
import com.example.expensemanager.security.UserPrincipal;
import com.example.expensemanager.tenant.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExpenseService {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CurrencyService currencyService;
    
    @Autowired
    private ExchangeRateService exchangeRateService;
    
    @Autowired
    private MessageService messageService;
    
    @Autowired
    private TranslationService translationService;

    public List<ExpenseDto> getAllExpenses() {
        Long userId = getCurrentUserId();
        return expenseRepository.findByUserId(userId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<ExpenseDto> getExpensesByDateRange(LocalDate startDate, LocalDate endDate) {
        Long userId = getCurrentUserId();
        return expenseRepository.findByUserIdAndDateBetween(userId, startDate, endDate).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public ExpenseDto getExpenseById(Long id) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("expense.not.found", new Object[]{id})));
        
        // Check if expense belongs to current user
        if (!expense.getUser().getId().equals(getCurrentUserId())) {
            throw new IllegalStateException(messageService.getMessage("expense.access.denied"));
        }
        
        return mapToDto(expense);
    }

    public ExpenseDto createExpense(ExpenseDto expenseDto) {
        Expense expense = new Expense();
        expense.setDescription(expenseDto.getDescription());
        expense.setAmount(expenseDto.getAmount());
        expense.setDate(expenseDto.getDate());
        expense.setNotes(expenseDto.getNotes());
        
        // Set category
        Category category = categoryRepository.findById(expenseDto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("category.not.found", new Object[]{expenseDto.getCategoryId()})));
        expense.setCategory(category);
        
        // Set user
        User user = userRepository.findById(getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("user.not.found")));
        expense.setUser(user);
        
        // Set currency (use provided currency or default based on user's language)
        Currency currency;
        if (expenseDto.getCurrencyId() != null) {
            currency = currencyService.getCurrencyEntityById(expenseDto.getCurrencyId());
        } else {
            // Get default currency based on user's language
            String languageCode = translationService.getCurrentLanguage();
            currency = getDefaultCurrencyForLanguage(languageCode);
        }
        expense.setCurrency(currency);
        
        Expense savedExpense = expenseRepository.save(expense);
        return mapToDto(savedExpense);
    }

    public ExpenseDto updateExpense(Long id, ExpenseDto expenseDto) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("expense.not.found", new Object[]{id})));
        
        // Check if expense belongs to current user
        if (!expense.getUser().getId().equals(getCurrentUserId())) {
            throw new IllegalStateException(messageService.getMessage("expense.access.denied"));
        }
        
        expense.setDescription(expenseDto.getDescription());
        expense.setAmount(expenseDto.getAmount());
        expense.setDate(expenseDto.getDate());
        expense.setNotes(expenseDto.getNotes());
        
        // Update category if changed
        if (!expense.getCategory().getId().equals(expenseDto.getCategoryId())) {
            Category category = categoryRepository.findById(expenseDto.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            messageService.getMessage("category.not.found", new Object[]{expenseDto.getCategoryId()})));
            expense.setCategory(category);
        }
        
        // Update currency if changed
        if (expenseDto.getCurrencyId() != null && 
                (expense.getCurrency() == null || !expense.getCurrency().getId().equals(expenseDto.getCurrencyId()))) {
            Currency currency = currencyService.getCurrencyEntityById(expenseDto.getCurrencyId());
            expense.setCurrency(currency);
        }
        
        Expense updatedExpense = expenseRepository.save(expense);
        return mapToDto(updatedExpense);
    }

    public void deleteExpense(Long id) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("expense.not.found", new Object[]{id})));
        
        // Check if expense belongs to current user
        if (!expense.getUser().getId().equals(getCurrentUserId())) {
            throw new IllegalStateException(messageService.getMessage("expense.access.denied"));
        }
        
        expenseRepository.delete(expense);
    }

    public Double getTotalExpenses() {
        Long userId = getCurrentUserId();
        String tenantId = TenantContext.getCurrentTenant();
        Double total = expenseRepository.getTotalExpensesByUser(userId, tenantId);
        return total != null ? total : 0.0;
    }

    public Double getTotalExpensesByDateRange(LocalDate startDate, LocalDate endDate) {
        Long userId = getCurrentUserId();
        String tenantId = TenantContext.getCurrentTenant();
        Double total = expenseRepository.getTotalExpensesByUserAndDateRange(userId, startDate, endDate, tenantId);
        return total != null ? total : 0.0;
    }

    public ExpenseDto mapToDto(Expense expense) {
        ExpenseDto dto = new ExpenseDto();
        dto.setId(expense.getId());
        dto.setDescription(expense.getDescription());
        dto.setAmount(expense.getAmount());
        dto.setDate(expense.getDate());
        dto.setCategoryId(expense.getCategory().getId());
        dto.setCategoryName(expense.getCategory().getName());
        dto.setNotes(expense.getNotes());
        
        // Set currency information
        if (expense.getCurrency() != null) {
            dto.setCurrencyId(expense.getCurrency().getId());
            dto.setCurrencyCode(expense.getCurrency().getCode());
            dto.setCurrencySymbol(expense.getCurrency().getSymbol());
            
            // Calculate converted amount to default currency
            try {
                Currency defaultCurrency = currencyService.getDefaultCurrencyEntity();
                if (!expense.getCurrency().equals(defaultCurrency)) {
                    BigDecimal convertedAmount = exchangeRateService.convertCurrency(
                            expense.getAmount(),
                            expense.getCurrency().getCode(),
                            defaultCurrency.getCode(),
                            expense.getDate()
                    );
                    dto.setConvertedAmount(convertedAmount);
                } else {
                    dto.setConvertedAmount(expense.getAmount());
                }
            } catch (Exception e) {
                // If conversion fails, use original amount
                dto.setConvertedAmount(expense.getAmount());
            }
        } else {
            // If no currency is set, use default
            Currency defaultCurrency = currencyService.getDefaultCurrencyEntity();
            dto.setCurrencyId(defaultCurrency.getId());
            dto.setCurrencyCode(defaultCurrency.getCode());
            dto.setCurrencySymbol(defaultCurrency.getSymbol());
            dto.setConvertedAmount(expense.getAmount());
        }
        
        return dto;
    }

    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return userPrincipal.getId();
    }
    
    /**
     * Get the default currency based on the user's language
     */
    private Currency getDefaultCurrencyForLanguage(String languageCode) {
        try {
            switch (languageCode.toLowerCase()) {
                case "en":
                    return currencyService.getCurrencyEntityByCode("USD");
                case "es":
                case "it":
                    return currencyService.getCurrencyEntityByCode("EUR");
                case "pt":
                default:
                    return currencyService.getCurrencyEntityByCode("BRL");
            }
        } catch (ResourceNotFoundException e) {
            // If the specific currency is not found, return the system default
            return currencyService.getDefaultCurrencyEntity();
        }
    }
}
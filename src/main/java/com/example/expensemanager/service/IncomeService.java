package com.example.expensemanager.service;

import com.example.expensemanager.dto.IncomeDto;
import com.example.expensemanager.entity.Currency;
import com.example.expensemanager.entity.Income;
import com.example.expensemanager.entity.User;
import com.example.expensemanager.exception.ResourceNotFoundException;
import com.example.expensemanager.repository.IncomeRepository;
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
public class IncomeService {

    @Autowired
    private IncomeRepository incomeRepository;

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

    public List<IncomeDto> getAllIncomes() {
        Long userId = getCurrentUserId();
        return incomeRepository.findByUserId(userId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<IncomeDto> getIncomesByDateRange(LocalDate startDate, LocalDate endDate) {
        Long userId = getCurrentUserId();
        return incomeRepository.findByUserIdAndDateBetween(userId, startDate, endDate).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public IncomeDto getIncomeById(Long id) {
        Income income = incomeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("income.not.found", new Object[]{id})));
        
        // Check if income belongs to current user
        if (!income.getUser().getId().equals(getCurrentUserId())) {
            throw new IllegalStateException(messageService.getMessage("income.access.denied"));
        }
        
        return mapToDto(income);
    }

    public IncomeDto createIncome(IncomeDto incomeDto) {
        Income income = new Income();
        income.setDescription(incomeDto.getDescription());
        income.setAmount(incomeDto.getAmount());
        income.setDate(incomeDto.getDate());
        income.setSource(incomeDto.getSource());
        income.setNotes(incomeDto.getNotes());
        
        // Set user
        User user = userRepository.findById(getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("user.not.found")));
        income.setUser(user);
        
        // Set currency (use provided currency or default based on user's language)
        Currency currency;
        if (incomeDto.getCurrencyId() != null) {
            currency = currencyService.getCurrencyEntityById(incomeDto.getCurrencyId());
        } else {
            // Get default currency based on user's language
            String languageCode = translationService.getCurrentLanguage();
            currency = getDefaultCurrencyForLanguage(languageCode);
        }
        income.setCurrency(currency);
        
        Income savedIncome = incomeRepository.save(income);
        return mapToDto(savedIncome);
    }

    public IncomeDto updateIncome(Long id, IncomeDto incomeDto) {
        Income income = incomeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("income.not.found", new Object[]{id})));
        
        // Check if income belongs to current user
        if (!income.getUser().getId().equals(getCurrentUserId())) {
            throw new IllegalStateException(messageService.getMessage("income.access.denied"));
        }
        
        income.setDescription(incomeDto.getDescription());
        income.setAmount(incomeDto.getAmount());
        income.setDate(incomeDto.getDate());
        income.setSource(incomeDto.getSource());
        income.setNotes(incomeDto.getNotes());
        
        // Update currency if changed
        if (incomeDto.getCurrencyId() != null && 
                (income.getCurrency() == null || !income.getCurrency().getId().equals(incomeDto.getCurrencyId()))) {
            Currency currency = currencyService.getCurrencyEntityById(incomeDto.getCurrencyId());
            income.setCurrency(currency);
        }
        
        Income updatedIncome = incomeRepository.save(income);
        return mapToDto(updatedIncome);
    }

    public void deleteIncome(Long id) {
        Income income = incomeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("income.not.found", new Object[]{id})));
        
        // Check if income belongs to current user
        if (!income.getUser().getId().equals(getCurrentUserId())) {
            throw new IllegalStateException(messageService.getMessage("income.access.denied"));
        }
        
        incomeRepository.delete(income);
    }

    public Double getTotalIncomes() {
        Long userId = getCurrentUserId();
        String tenantId = TenantContext.getCurrentTenant();
        Double total = incomeRepository.getTotalIncomeByUser(userId, tenantId);
        return total != null ? total : 0.0;
    }

    public Double getTotalIncomesByDateRange(LocalDate startDate, LocalDate endDate) {
        Long userId = getCurrentUserId();
        String tenantId = TenantContext.getCurrentTenant();
        Double total = incomeRepository.getTotalIncomeByUserAndDateRange(userId, startDate, endDate, tenantId);
        return total != null ? total : 0.0;
    }

    public IncomeDto mapToDto(Income income) {
        IncomeDto dto = new IncomeDto();
        dto.setId(income.getId());
        dto.setDescription(income.getDescription());
        dto.setAmount(income.getAmount());
        dto.setDate(income.getDate());
        dto.setSource(income.getSource());
        dto.setNotes(income.getNotes());
        
        // Set currency information
        if (income.getCurrency() != null) {
            dto.setCurrencyId(income.getCurrency().getId());
            dto.setCurrencyCode(income.getCurrency().getCode());
            dto.setCurrencySymbol(income.getCurrency().getSymbol());
            
            // Calculate converted amount to default currency
            try {
                Currency defaultCurrency = currencyService.getDefaultCurrencyEntity();
                if (!income.getCurrency().equals(defaultCurrency)) {
                    BigDecimal convertedAmount = exchangeRateService.convertCurrency(
                            income.getAmount(),
                            income.getCurrency().getCode(),
                            defaultCurrency.getCode(),
                            income.getDate()
                    );
                    dto.setConvertedAmount(convertedAmount);
                } else {
                    dto.setConvertedAmount(income.getAmount());
                }
            } catch (Exception e) {
                // If conversion fails, use original amount
                dto.setConvertedAmount(income.getAmount());
            }
        } else {
            // If no currency is set, use default
            Currency defaultCurrency = currencyService.getDefaultCurrencyEntity();
            dto.setCurrencyId(defaultCurrency.getId());
            dto.setCurrencyCode(defaultCurrency.getCode());
            dto.setCurrencySymbol(defaultCurrency.getSymbol());
            dto.setConvertedAmount(income.getAmount());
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
package com.example.expensemanager.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExchangeRateDto {
    private Long id;
    
    @NotNull(message = "Source currency is required")
    private Long sourceCurrencyId;
    
    private String sourceCurrencyCode;
    
    @NotNull(message = "Target currency is required")
    private Long targetCurrencyId;
    
    private String targetCurrencyCode;
    
    @NotNull(message = "Exchange rate is required")
    @Positive(message = "Exchange rate must be positive")
    private BigDecimal rate;
    
    @NotNull(message = "Rate date is required")
    private LocalDate rateDate;
}
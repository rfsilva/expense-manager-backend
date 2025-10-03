package com.example.expensemanager.service;

import com.example.expensemanager.dto.ExchangeRateDto;
import com.example.expensemanager.entity.Currency;
import com.example.expensemanager.entity.ExchangeRate;
import com.example.expensemanager.exception.ResourceNotFoundException;
import com.example.expensemanager.repository.ExchangeRateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExchangeRateService {

    @Autowired
    private ExchangeRateRepository exchangeRateRepository;
    
    @Autowired
    private CurrencyService currencyService;
    
    @Autowired
    private MessageService messageService;

    public List<ExchangeRateDto> getAllExchangeRates() {
        return exchangeRateRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    public List<ExchangeRateDto> getExchangeRatesByDate(LocalDate date) {
        return exchangeRateRepository.findByRateDate(date).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public ExchangeRateDto getExchangeRateById(Long id) {
        ExchangeRate exchangeRate = exchangeRateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("exchange.rate.not.found", new Object[]{id})));
        return mapToDto(exchangeRate);
    }
    
    public ExchangeRateDto getExchangeRate(String sourceCurrencyCode, String targetCurrencyCode, LocalDate date) {
        Currency sourceCurrency = currencyService.getCurrencyEntityByCode(sourceCurrencyCode);
        Currency targetCurrency = currencyService.getCurrencyEntityByCode(targetCurrencyCode);
        
        ExchangeRate exchangeRate = exchangeRateRepository
                .findBySourceCurrencyAndTargetCurrencyAndRateDate(sourceCurrency, targetCurrency, date)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("exchange.rate.not.found.for.date", 
                                new Object[]{sourceCurrencyCode, targetCurrencyCode, date})));
        
        return mapToDto(exchangeRate);
    }
    
    /**
     * Get the latest exchange rate available up to the specified date
     */
    public ExchangeRateDto getLatestExchangeRate(String sourceCurrencyCode, String targetCurrencyCode, LocalDate date) {
        Currency sourceCurrency = currencyService.getCurrencyEntityByCode(sourceCurrencyCode);
        Currency targetCurrency = currencyService.getCurrencyEntityByCode(targetCurrencyCode);
        
        List<ExchangeRate> rates = exchangeRateRepository
                .findLatestExchangeRate(sourceCurrency, targetCurrency, date);
        
        if (rates.isEmpty()) {
            throw new ResourceNotFoundException(
                    messageService.getMessage("exchange.rate.not.found.latest", 
                            new Object[]{sourceCurrencyCode, targetCurrencyCode, date}));
        }
        
        // The first result is the most recent one due to the ORDER BY clause
        return mapToDto(rates.get(0));
    }

    @Transactional
    public ExchangeRateDto createExchangeRate(ExchangeRateDto exchangeRateDto) {
        Currency sourceCurrency = currencyService.getCurrencyEntityById(exchangeRateDto.getSourceCurrencyId());
        Currency targetCurrency = currencyService.getCurrencyEntityById(exchangeRateDto.getTargetCurrencyId());
        
        // Check if an exchange rate already exists for this currency pair and date
        exchangeRateRepository
                .findBySourceCurrencyAndTargetCurrencyAndRateDate(
                        sourceCurrency, targetCurrency, exchangeRateDto.getRateDate())
                .ifPresent(existing -> {
                    throw new IllegalStateException(
                            messageService.getMessage("exchange.rate.already.exists", 
                                    new Object[]{sourceCurrency.getCode(), targetCurrency.getCode(), 
                                    exchangeRateDto.getRateDate()}));
                });
        
        ExchangeRate exchangeRate = new ExchangeRate();
        exchangeRate.setSourceCurrency(sourceCurrency);
        exchangeRate.setTargetCurrency(targetCurrency);
        exchangeRate.setRate(exchangeRateDto.getRate());
        exchangeRate.setRateDate(exchangeRateDto.getRateDate());
        
        ExchangeRate savedExchangeRate = exchangeRateRepository.save(exchangeRate);
        
        // Create the inverse rate automatically
        if (!sourceCurrency.equals(targetCurrency)) {
            ExchangeRate inverseRate = new ExchangeRate();
            inverseRate.setSourceCurrency(targetCurrency);
            inverseRate.setTargetCurrency(sourceCurrency);
            inverseRate.setRate(BigDecimal.ONE.divide(exchangeRateDto.getRate(), 10, RoundingMode.HALF_UP));
            inverseRate.setRateDate(exchangeRateDto.getRateDate());
            exchangeRateRepository.save(inverseRate);
        }
        
        return mapToDto(savedExchangeRate);
    }

    @Transactional
    public ExchangeRateDto updateExchangeRate(Long id, ExchangeRateDto exchangeRateDto) {
        ExchangeRate exchangeRate = exchangeRateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("exchange.rate.not.found", new Object[]{id})));
        
        Currency sourceCurrency = currencyService.getCurrencyEntityById(exchangeRateDto.getSourceCurrencyId());
        Currency targetCurrency = currencyService.getCurrencyEntityById(exchangeRateDto.getTargetCurrencyId());
        
        // If changing currency pair or date, check for conflicts
        if (!exchangeRate.getSourceCurrency().equals(sourceCurrency) || 
            !exchangeRate.getTargetCurrency().equals(targetCurrency) ||
            !exchangeRate.getRateDate().equals(exchangeRateDto.getRateDate())) {
            
            exchangeRateRepository
                    .findBySourceCurrencyAndTargetCurrencyAndRateDate(
                            sourceCurrency, targetCurrency, exchangeRateDto.getRateDate())
                    .ifPresent(existing -> {
                        if (!existing.getId().equals(id)) {
                            throw new IllegalStateException(
                                    messageService.getMessage("exchange.rate.already.exists", 
                                            new Object[]{sourceCurrency.getCode(), targetCurrency.getCode(), 
                                            exchangeRateDto.getRateDate()}));
                        }
                    });
        }
        
        exchangeRate.setSourceCurrency(sourceCurrency);
        exchangeRate.setTargetCurrency(targetCurrency);
        exchangeRate.setRate(exchangeRateDto.getRate());
        exchangeRate.setRateDate(exchangeRateDto.getRateDate());
        
        ExchangeRate updatedExchangeRate = exchangeRateRepository.save(exchangeRate);
        return mapToDto(updatedExchangeRate);
    }

    @Transactional
    public void deleteExchangeRate(Long id) {
        ExchangeRate exchangeRate = exchangeRateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("exchange.rate.not.found", new Object[]{id})));
        
        exchangeRateRepository.delete(exchangeRate);
    }
    
    /**
     * Convert an amount from one currency to another using the latest available exchange rate
     */
    public BigDecimal convertCurrency(BigDecimal amount, String sourceCurrencyCode, 
                                     String targetCurrencyCode, LocalDate date) {
        // If currencies are the same, no conversion needed
        if (sourceCurrencyCode.equals(targetCurrencyCode)) {
            return amount;
        }
        
        try {
            ExchangeRateDto exchangeRate = getLatestExchangeRate(sourceCurrencyCode, targetCurrencyCode, date);
            return amount.multiply(exchangeRate.getRate()).setScale(2, RoundingMode.HALF_UP);
        } catch (ResourceNotFoundException e) {
            // If no direct conversion rate is found, try to convert through the default currency
            Currency defaultCurrency = currencyService.getDefaultCurrencyEntity();
            String defaultCurrencyCode = defaultCurrency.getCode();
            
            // Skip if either source or target is already the default currency
            if (sourceCurrencyCode.equals(defaultCurrencyCode) || targetCurrencyCode.equals(defaultCurrencyCode)) {
                throw e;
            }
            
            // Convert source -> default -> target
            try {
                ExchangeRateDto sourceToDefault = getLatestExchangeRate(sourceCurrencyCode, defaultCurrencyCode, date);
                ExchangeRateDto defaultToTarget = getLatestExchangeRate(defaultCurrencyCode, targetCurrencyCode, date);
                
                BigDecimal amountInDefault = amount.multiply(sourceToDefault.getRate());
                return amountInDefault.multiply(defaultToTarget.getRate()).setScale(2, RoundingMode.HALF_UP);
            } catch (ResourceNotFoundException ex) {
                throw new ResourceNotFoundException(
                        messageService.getMessage("exchange.rate.conversion.not.possible", 
                                new Object[]{sourceCurrencyCode, targetCurrencyCode}));
            }
        }
    }
    
    public ExchangeRateDto mapToDto(ExchangeRate exchangeRate) {
        ExchangeRateDto dto = new ExchangeRateDto();
        dto.setId(exchangeRate.getId());
        dto.setSourceCurrencyId(exchangeRate.getSourceCurrency().getId());
        dto.setSourceCurrencyCode(exchangeRate.getSourceCurrency().getCode());
        dto.setTargetCurrencyId(exchangeRate.getTargetCurrency().getId());
        dto.setTargetCurrencyCode(exchangeRate.getTargetCurrency().getCode());
        dto.setRate(exchangeRate.getRate());
        dto.setRateDate(exchangeRate.getRateDate());
        return dto;
    }
}
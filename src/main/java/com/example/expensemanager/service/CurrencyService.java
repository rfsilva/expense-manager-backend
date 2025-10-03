package com.example.expensemanager.service;

import com.example.expensemanager.dto.CurrencyDto;
import com.example.expensemanager.entity.Currency;
import com.example.expensemanager.exception.ResourceNotFoundException;
import com.example.expensemanager.repository.CurrencyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CurrencyService {

    @Autowired
    private CurrencyRepository currencyRepository;
    
    @Autowired
    private MessageService messageService;

    public List<CurrencyDto> getAllCurrencies() {
        return currencyRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public CurrencyDto getCurrencyById(Long id) {
        Currency currency = currencyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("currency.not.found", new Object[]{id})));
        return mapToDto(currency);
    }
    
    public CurrencyDto getCurrencyByCode(String code) {
        Currency currency = currencyRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("currency.code.not.found", new Object[]{code})));
        return mapToDto(currency);
    }
    
    public CurrencyDto getDefaultCurrency() {
        Currency currency = currencyRepository.findByIsDefaultTrue()
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("currency.default.not.found")));
        return mapToDto(currency);
    }

    @Transactional
    public CurrencyDto createCurrency(CurrencyDto currencyDto) {
        Currency currency = new Currency();
        currency.setCode(currencyDto.getCode().toUpperCase());
        currency.setName(currencyDto.getName());
        currency.setSymbol(currencyDto.getSymbol());
        currency.setIsDefault(currencyDto.getIsDefault() != null && currencyDto.getIsDefault());
        
        // If this currency is set as default, unset any existing default
        if (currency.getIsDefault()) {
            currencyRepository.findByIsDefaultTrue()
                    .ifPresent(existingDefault -> {
                        existingDefault.setIsDefault(false);
                        currencyRepository.save(existingDefault);
                    });
        }
        
        Currency savedCurrency = currencyRepository.save(currency);
        return mapToDto(savedCurrency);
    }

    @Transactional
    public CurrencyDto updateCurrency(Long id, CurrencyDto currencyDto) {
        Currency currency = currencyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("currency.not.found", new Object[]{id})));
        
        currency.setCode(currencyDto.getCode().toUpperCase());
        currency.setName(currencyDto.getName());
        currency.setSymbol(currencyDto.getSymbol());
        
        // Handle default currency changes
        if (currencyDto.getIsDefault() != null && currencyDto.getIsDefault() && !currency.getIsDefault()) {
            // This currency is being set as default, unset any existing default
            currencyRepository.findByIsDefaultTrue()
                    .ifPresent(existingDefault -> {
                        existingDefault.setIsDefault(false);
                        currencyRepository.save(existingDefault);
                    });
            currency.setIsDefault(true);
        } else if (currencyDto.getIsDefault() != null && !currencyDto.getIsDefault() && currency.getIsDefault()) {
            // Cannot unset the default currency without setting another one
            throw new IllegalStateException(messageService.getMessage("currency.default.required"));
        }
        
        Currency updatedCurrency = currencyRepository.save(currency);
        return mapToDto(updatedCurrency);
    }

    @Transactional
    public void deleteCurrency(Long id) {
        Currency currency = currencyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("currency.not.found", new Object[]{id})));
        
        // Prevent deletion of default currency
        if (currency.getIsDefault()) {
            throw new IllegalStateException(messageService.getMessage("currency.default.delete"));
        }
        
        currencyRepository.delete(currency);
    }
    
    public CurrencyDto mapToDto(Currency currency) {
        CurrencyDto dto = new CurrencyDto();
        dto.setId(currency.getId());
        dto.setCode(currency.getCode());
        dto.setName(currency.getName());
        dto.setSymbol(currency.getSymbol());
        dto.setIsDefault(currency.getIsDefault());
        return dto;
    }
    
    public Currency getDefaultCurrencyEntity() {
        return currencyRepository.findByIsDefaultTrue()
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("currency.default.not.found")));
    }
    
    public Currency getCurrencyEntityByCode(String code) {
        return currencyRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("currency.code.not.found", new Object[]{code})));
    }
    
    public Currency getCurrencyEntityById(Long id) {
        return currencyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageService.getMessage("currency.not.found", new Object[]{id})));
    }
}
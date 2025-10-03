package com.example.expensemanager.service;

import com.example.expensemanager.dto.ExchangeRateDto;
import com.example.expensemanager.entity.Currency;
import com.example.expensemanager.repository.CurrencyRepository;
import com.example.expensemanager.tenant.TenantContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExchangeRateImportService {
    private static final Logger logger = LoggerFactory.getLogger(ExchangeRateImportService.class);
    
    @Value("${exchange.rate.api.url:https://api.exchangerate.host/latest}")
    private String exchangeRateApiUrl;
    
    @Autowired
    private ExchangeRateService exchangeRateService;
    
    @Autowired
    private CurrencyRepository currencyRepository;
    
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Scheduled task to import exchange rates daily at 1:00 AM
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void importDailyExchangeRates() {
        logger.info("Starting daily exchange rate import");
        
        List<Currency> currencies = currencyRepository.findAll();
        if (currencies.isEmpty()) {
            logger.warn("No currencies found in the database. Skipping exchange rate import.");
            return;
        }
        
        // Get the base currency (default currency)
        Currency baseCurrency = currencyRepository.findByIsDefaultTrue()
                .orElse(currencies.get(0));
        
        try {
            // For each tenant, import exchange rates
            List<String> tenants = getAllTenants();
            for (String tenant : tenants) {
                TenantContext.setCurrentTenant(tenant);
                importExchangeRatesForTenant(baseCurrency);
            }
            
            logger.info("Daily exchange rate import completed successfully");
        } catch (Exception e) {
            logger.error("Error during exchange rate import: {}", e.getMessage(), e);
        } finally {
            TenantContext.clear();
        }
    }
    
    private void importExchangeRatesForTenant(Currency baseCurrency) {
        try {
            String url = exchangeRateApiUrl + "?base=" + baseCurrency.getCode();
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                
                // Check if the API request was successful
                if (root.has("success") && !root.get("success").asBoolean()) {
                    logger.error("API returned error: {}", response.getBody());
                    return;
                }
                
                // Get the date from the response or use current date
                LocalDate rateDate = LocalDate.now();
                if (root.has("date")) {
                    rateDate = LocalDate.parse(root.get("date").asText());
                }
                
                // Get the rates
                if (root.has("rates")) {
                    JsonNode rates = root.get("rates");
                    List<Currency> currencies = currencyRepository.findAll();
                    
                    for (Currency targetCurrency : currencies) {
                        if (rates.has(targetCurrency.getCode())) {
                            BigDecimal rate = BigDecimal.valueOf(rates.get(targetCurrency.getCode()).asDouble());
                            
                            ExchangeRateDto dto = new ExchangeRateDto();
                            dto.setSourceCurrencyId(baseCurrency.getId());
                            dto.setTargetCurrencyId(targetCurrency.getId());
                            dto.setRate(rate);
                            dto.setRateDate(rateDate);
                            
                            try {
                                exchangeRateService.createExchangeRate(dto);
                                logger.info("Imported exchange rate: {} to {} = {} for date {}", 
                                        baseCurrency.getCode(), targetCurrency.getCode(), rate, rateDate);
                            } catch (Exception e) {
                                // Skip if rate already exists
                                logger.debug("Skipping existing rate: {} to {} for date {}", 
                                        baseCurrency.getCode(), targetCurrency.getCode(), rateDate);
                            }
                        }
                    }
                }
            } else {
                logger.error("Failed to fetch exchange rates. Status: {}", response.getStatusCode());
            }
        } catch (Exception e) {
            logger.error("Error importing exchange rates: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Get all tenants in the system
     * This is a simplified implementation - in a real system, you would get this from a tenant repository
     */
    private List<String> getAllTenants() {
        // In a real implementation, you would fetch this from a tenant repository
        List<String> tenants = new ArrayList<>();
        tenants.add("tenant1"); // Default tenant
        
        // Add more tenants as needed
        
        return tenants;
    }
    
    /**
     * Manual trigger for exchange rate import (for testing or admin use)
     */
    public void triggerManualImport() {
        importDailyExchangeRates();
    }
}
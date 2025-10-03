package com.example.expensemanager.controller;

import com.example.expensemanager.dto.ExchangeRateDto;
import com.example.expensemanager.service.ExchangeRateImportService;
import com.example.expensemanager.service.ExchangeRateService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/exchange-rates")
public class ExchangeRateController {

    @Autowired
    private ExchangeRateService exchangeRateService;
    
    @Autowired
    private ExchangeRateImportService exchangeRateImportService;

    @GetMapping
    public ResponseEntity<List<ExchangeRateDto>> getAllExchangeRates() {
        return ResponseEntity.ok(exchangeRateService.getAllExchangeRates());
    }
    
    @GetMapping("/date")
    public ResponseEntity<List<ExchangeRateDto>> getExchangeRatesByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(exchangeRateService.getExchangeRatesByDate(date));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExchangeRateDto> getExchangeRateById(@PathVariable Long id) {
        return ResponseEntity.ok(exchangeRateService.getExchangeRateById(id));
    }
    
    @GetMapping("/pair")
    public ResponseEntity<ExchangeRateDto> getExchangeRate(
            @RequestParam String sourceCurrency,
            @RequestParam String targetCurrency,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(exchangeRateService.getExchangeRate(sourceCurrency, targetCurrency, date));
    }
    
    @GetMapping("/latest")
    public ResponseEntity<ExchangeRateDto> getLatestExchangeRate(
            @RequestParam String sourceCurrency,
            @RequestParam String targetCurrency,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(exchangeRateService.getLatestExchangeRate(sourceCurrency, targetCurrency, date));
    }
    
    @GetMapping("/convert")
    public ResponseEntity<BigDecimal> convertCurrency(
            @RequestParam BigDecimal amount,
            @RequestParam String sourceCurrency,
            @RequestParam String targetCurrency,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(exchangeRateService.convertCurrency(amount, sourceCurrency, targetCurrency, date));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ExchangeRateDto> createExchangeRate(@Valid @RequestBody ExchangeRateDto exchangeRateDto) {
        return ResponseEntity.ok(exchangeRateService.createExchangeRate(exchangeRateDto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ExchangeRateDto> updateExchangeRate(
            @PathVariable Long id, @Valid @RequestBody ExchangeRateDto exchangeRateDto) {
        return ResponseEntity.ok(exchangeRateService.updateExchangeRate(id, exchangeRateDto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteExchangeRate(@PathVariable Long id) {
        exchangeRateService.deleteExchangeRate(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> triggerManualImport() {
        exchangeRateImportService.triggerManualImport();
        return ResponseEntity.ok().build();
    }
}
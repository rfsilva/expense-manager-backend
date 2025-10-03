package com.example.expensemanager.controller;

import com.example.expensemanager.dto.BalanceDto;
import com.example.expensemanager.dto.ReportRequestDto;
import com.example.expensemanager.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/balance")
    public ResponseEntity<BalanceDto> getBalance() {
        return ResponseEntity.ok(reportService.getBalance());
    }

    @GetMapping("/balance/date-range")
    public ResponseEntity<BalanceDto> getBalanceByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(reportService.getBalanceByDateRange(startDate, endDate));
    }

    @PostMapping("/generate")
    public ResponseEntity<Map<String, Object>> generateReport(@RequestBody ReportRequestDto reportRequest) {
        return ResponseEntity.ok(reportService.generateReport(
                reportRequest.getStartDate(),
                reportRequest.getEndDate(),
                reportRequest.getGroupBy()
        ));
    }
}
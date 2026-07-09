package com.dairy.controller;

import com.dairy.dto.ProfitDTO;
import com.dairy.service.ProfitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/profits")
@CrossOrigin(origins = "*")
public class ProfitController {

    private final ProfitService profitService;

    @Autowired
    public ProfitController(ProfitService profitService) {
        this.profitService = profitService;
    }

    @GetMapping
    public ResponseEntity<List<ProfitDTO>> getAllProfits() {
        return ResponseEntity.ok(profitService.getAllProfits());
    }

    @GetMapping("/month")
    public ResponseEntity<ProfitDTO> getProfitByMonth(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate monthDate) {
        return ResponseEntity.ok(profitService.getProfitByMonth(monthDate));
    }

    @PostMapping
    public ResponseEntity<ProfitDTO> recordMonthlyProfit(@RequestBody ProfitDTO profitDTO) {
        ProfitDTO saved = profitService.recordMonthlyProfit(profitDTO);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping("/analytics")
    public ResponseEntity<Map<String, Object>> getProfitAnalytics(
            @RequestParam int year,
            @RequestParam int month,
            @RequestParam(required = false) BigDecimal pricePerLiter) {
        
        Map<String, Object> analytics = profitService.calculateProfitAnalytics(year, month, pricePerLiter);
        return ResponseEntity.ok(analytics);
    }
}

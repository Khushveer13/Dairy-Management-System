package com.dairy.controller;

import com.dairy.dto.MilkRecordDTO;
import com.dairy.service.MilkRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/milk-records")
@CrossOrigin(origins = "*")
public class MilkRecordController {

    private final MilkRecordService milkRecordService;

    @Autowired
    public MilkRecordController(MilkRecordService milkRecordService) {
        this.milkRecordService = milkRecordService;
    }

    @GetMapping
    public ResponseEntity<List<MilkRecordDTO>> getAllRecords(
            @RequestParam(required = false) Long cowId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        if (cowId != null) {
            return ResponseEntity.ok(milkRecordService.getRecordsByCowId(cowId));
        } else if (startDate != null && endDate != null) {
            return ResponseEntity.ok(milkRecordService.getRecordsByDateRange(startDate, endDate));
        }
        return ResponseEntity.ok(milkRecordService.getAllRecords());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MilkRecordDTO> getRecordById(@PathVariable Long id) {
        return ResponseEntity.ok(milkRecordService.getRecordById(id));
    }

    @PostMapping
    public ResponseEntity<MilkRecordDTO> createRecord(@RequestBody MilkRecordDTO recordDTO) {
        MilkRecordDTO createdRecord = milkRecordService.createRecord(recordDTO);
        return new ResponseEntity<>(createdRecord, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MilkRecordDTO> updateRecord(@PathVariable Long id, @RequestBody MilkRecordDTO recordDTO) {
        return ResponseEntity.ok(milkRecordService.updateRecord(id, recordDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecord(@PathVariable Long id) {
        milkRecordService.deleteRecord(id);
        return ResponseEntity.noContent().build();
    }
}

package com.dairy.service;

import com.dairy.dto.MilkRecordDTO;
import java.time.LocalDate;
import java.util.List;

public interface MilkRecordService {
    List<MilkRecordDTO> getAllRecords();
    MilkRecordDTO getRecordById(Long id);
    List<MilkRecordDTO> getRecordsByCowId(Long cowId);
    List<MilkRecordDTO> getRecordsByDateRange(LocalDate startDate, LocalDate endDate);
    MilkRecordDTO createRecord(MilkRecordDTO recordDTO);
    MilkRecordDTO updateRecord(Long id, MilkRecordDTO recordDTO);
    void deleteRecord(Long id);
}

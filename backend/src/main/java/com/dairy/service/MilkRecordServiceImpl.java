package com.dairy.service;

import com.dairy.dto.MilkRecordDTO;
import com.dairy.exception.DuplicateResourceException;
import com.dairy.exception.ResourceNotFoundException;
import com.dairy.model.Cow;
import com.dairy.model.MilkRecord;
import com.dairy.repository.CowRepository;
import com.dairy.repository.MilkRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MilkRecordServiceImpl implements MilkRecordService {

    private final MilkRecordRepository milkRecordRepository;
    private final CowRepository cowRepository;

    @Autowired
    public MilkRecordServiceImpl(MilkRecordRepository milkRecordRepository, CowRepository cowRepository) {
        this.milkRecordRepository = milkRecordRepository;
        this.cowRepository = cowRepository;
    }

    @Override
    public List<MilkRecordDTO> getAllRecords() {
        return milkRecordRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public MilkRecordDTO getRecordById(Long id) {
        MilkRecord record = milkRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Milk record not found with id: " + id));
        return convertToDTO(record);
    }

    @Override
    public List<MilkRecordDTO> getRecordsByCowId(Long cowId) {
        if (!cowRepository.existsById(cowId)) {
            throw new ResourceNotFoundException("Cow not found with id: " + cowId);
        }
        return milkRecordRepository.findByCowId(cowId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<MilkRecordDTO> getRecordsByDateRange(LocalDate startDate, LocalDate endDate) {
        return milkRecordRepository.findByDateBetween(startDate, endDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public MilkRecordDTO createRecord(MilkRecordDTO recordDTO) {
        Cow cow = cowRepository.findById(recordDTO.getCowId())
                .orElseThrow(() -> new ResourceNotFoundException("Cow not found with id: " + recordDTO.getCowId()));

        if (milkRecordRepository.findByCowIdAndDate(cow.getId(), recordDTO.getDate()).isPresent()) {
            throw new DuplicateResourceException("Milk record already exists for Cow with tag " 
                    + cow.getTagNumber() + " on date " + recordDTO.getDate());
        }

        MilkRecord record = convertToEntity(recordDTO, cow);
        MilkRecord savedRecord = milkRecordRepository.save(record);
        return convertToDTO(savedRecord);
    }

    @Override
    public MilkRecordDTO updateRecord(Long id, MilkRecordDTO recordDTO) {
        MilkRecord existingRecord = milkRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Milk record not found with id: " + id));

        boolean cowChanged = !existingRecord.getCow().getId().equals(recordDTO.getCowId());
        boolean dateChanged = !existingRecord.getDate().equals(recordDTO.getDate());

        Cow cow = existingRecord.getCow();
        if (cowChanged) {
            cow = cowRepository.findById(recordDTO.getCowId())
                    .orElseThrow(() -> new ResourceNotFoundException("Cow not found with id: " + recordDTO.getCowId()));
            existingRecord.setCow(cow);
        }

        if (dateChanged) {
            existingRecord.setDate(recordDTO.getDate());
        }

        if (cowChanged || dateChanged) {
            if (milkRecordRepository.findByCowIdAndDate(cow.getId(), existingRecord.getDate()).isPresent()) {
                throw new DuplicateResourceException("Milk record already exists for Cow with tag " 
                        + cow.getTagNumber() + " on date " + existingRecord.getDate());
            }
        }

        existingRecord.setMorningMilk(recordDTO.getMorningMilk());
        existingRecord.setEveningMilk(recordDTO.getEveningMilk());

        MilkRecord updatedRecord = milkRecordRepository.save(existingRecord);
        return convertToDTO(updatedRecord);
    }

    @Override
    public void deleteRecord(Long id) {
        MilkRecord record = milkRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Milk record not found with id: " + id));
        milkRecordRepository.delete(record);
    }

    private MilkRecordDTO convertToDTO(MilkRecord record) {
        MilkRecordDTO dto = new MilkRecordDTO();
        dto.setRecordId(record.getRecordId());
        dto.setCowId(record.getCow().getId());
        dto.setCowTagNumber(record.getCow().getTagNumber());
        dto.setDate(record.getDate());
        dto.setMorningMilk(record.getMorningMilk());
        dto.setEveningMilk(record.getEveningMilk());
        if (record.getTotalMilk() != null) {
            dto.setTotalMilk(record.getTotalMilk());
        } else {
            BigDecimal morning = record.getMorningMilk() != null ? record.getMorningMilk() : BigDecimal.ZERO;
            BigDecimal evening = record.getEveningMilk() != null ? record.getEveningMilk() : BigDecimal.ZERO;
            dto.setTotalMilk(morning.add(evening));
        }
        return dto;
    }

    private MilkRecord convertToEntity(MilkRecordDTO dto, Cow cow) {
        MilkRecord record = new MilkRecord();
        record.setRecordId(dto.getRecordId());
        record.setCow(cow);
        record.setDate(dto.getDate());
        record.setMorningMilk(dto.getMorningMilk());
        record.setEveningMilk(dto.getEveningMilk());
        return record;
    }
}

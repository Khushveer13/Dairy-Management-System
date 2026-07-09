package com.dairy.service;

import com.dairy.dto.MilkRecordDTO;
import com.dairy.exception.DuplicateResourceException;
import com.dairy.exception.ResourceNotFoundException;
import com.dairy.model.Cow;
import com.dairy.model.MilkRecord;
import com.dairy.repository.CowRepository;
import com.dairy.repository.MilkRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MilkRecordServiceTest {

    @Mock
    private MilkRecordRepository milkRecordRepository;

    @Mock
    private CowRepository cowRepository;

    @InjectMocks
    private MilkRecordServiceImpl milkRecordService;

    private Cow cow;
    private MilkRecord record;
    private MilkRecordDTO recordDTO;

    @BeforeEach
    void setUp() {
        cow = Cow.builder()
                .id(1L)
                .tagNumber("COW-001")
                .breed("Jersey")
                .dateOfBirth(LocalDate.of(2023, 1, 1))
                .status("ACTIVE")
                .build();

        record = MilkRecord.builder()
                .recordId(1L)
                .cow(cow)
                .date(LocalDate.of(2026, 6, 1))
                .morningMilk(new BigDecimal("10.00"))
                .eveningMilk(new BigDecimal("8.00"))
                .totalMilk(new BigDecimal("18.00"))
                .build();

        recordDTO = new MilkRecordDTO();
        recordDTO.setCowId(1L);
        recordDTO.setDate(LocalDate.of(2026, 6, 1));
        recordDTO.setMorningMilk(new BigDecimal("10.00"));
        recordDTO.setEveningMilk(new BigDecimal("8.00"));
    }

    @Test
    void testGetAllRecords() {
        when(milkRecordRepository.findAll()).thenReturn(Arrays.asList(record));
        List<MilkRecordDTO> result = milkRecordService.getAllRecords();
        assertEquals(1, result.size());
        assertEquals("COW-001", result.get(0).getCowTagNumber());
    }

    @Test
    void testGetRecordByIdSuccess() {
        when(milkRecordRepository.findById(1L)).thenReturn(Optional.of(record));
        MilkRecordDTO result = milkRecordService.getRecordById(1L);
        assertNotNull(result);
        assertEquals(new BigDecimal("18.00"), result.getTotalMilk());
    }

    @Test
    void testCreateRecordSuccess() {
        when(cowRepository.findById(1L)).thenReturn(Optional.of(cow));
        when(milkRecordRepository.findByCowIdAndDate(1L, recordDTO.getDate())).thenReturn(Optional.empty());
        when(milkRecordRepository.save(any(MilkRecord.class))).thenReturn(record);

        MilkRecordDTO result = milkRecordService.createRecord(recordDTO);
        assertNotNull(result);
        assertEquals(1L, result.getCowId());
    }

    @Test
    void testCreateRecordDuplicate() {
        when(cowRepository.findById(1L)).thenReturn(Optional.of(cow));
        when(milkRecordRepository.findByCowIdAndDate(1L, recordDTO.getDate())).thenReturn(Optional.of(record));

        assertThrows(DuplicateResourceException.class, () -> milkRecordService.createRecord(recordDTO));
    }

    @Test
    void testDeleteRecord() {
        when(milkRecordRepository.findById(1L)).thenReturn(Optional.of(record));
        doNothing().when(milkRecordRepository).delete(record);

        milkRecordService.deleteRecord(1L);
        verify(milkRecordRepository, times(1)).delete(record);
    }
}

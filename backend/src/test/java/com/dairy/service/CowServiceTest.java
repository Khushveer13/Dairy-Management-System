package com.dairy.service;

import com.dairy.dto.CowDTO;
import com.dairy.exception.DuplicateResourceException;
import com.dairy.exception.ResourceNotFoundException;
import com.dairy.model.Cow;
import com.dairy.repository.CowRepository;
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
public class CowServiceTest {

    @Mock
    private CowRepository cowRepository;

    @InjectMocks
    private CowServiceImpl cowService;

    private Cow cow1;
    private Cow cow2;
    private CowDTO cowDTO;

    @BeforeEach
    void setUp() {
        cow1 = Cow.builder()
                .id(1L)
                .tagNumber("COW-001")
                .breed("Holstein")
                .dateOfBirth(LocalDate.of(2022, 1, 1))
                .weight(new BigDecimal("600.00"))
                .status("ACTIVE")
                .build();

        cow2 = Cow.builder()
                .id(2L)
                .tagNumber("COW-002")
                .breed("Jersey")
                .dateOfBirth(LocalDate.of(2023, 1, 1))
                .weight(new BigDecimal("450.00"))
                .status("ACTIVE")
                .build();

        cowDTO = new CowDTO();
        cowDTO.setTagNumber("COW-001");
        cowDTO.setBreed("Holstein");
        cowDTO.setDateOfBirth(LocalDate.of(2022, 1, 1));
        cowDTO.setWeight(new BigDecimal("600.00"));
        cowDTO.setStatus("ACTIVE");
    }

    @Test
    void testGetAllCows() {
        when(cowRepository.findAll()).thenReturn(Arrays.asList(cow1, cow2));
        List<CowDTO> result = cowService.getAllCows();
        assertEquals(2, result.size());
        assertEquals("COW-001", result.get(0).getTagNumber());
    }

    @Test
    void testGetCowByIdSuccess() {
        when(cowRepository.findById(1L)).thenReturn(Optional.of(cow1));
        CowDTO result = cowService.getCowById(1L);
        assertNotNull(result);
        assertEquals("COW-001", result.getTagNumber());
    }

    @Test
    void testGetCowByIdNotFound() {
        when(cowRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> cowService.getCowById(99L));
    }

    @Test
    void testCreateCowSuccess() {
        when(cowRepository.findByTagNumber("COW-001")).thenReturn(Optional.empty());
        when(cowRepository.save(any(Cow.class))).thenReturn(cow1);

        CowDTO result = cowService.createCow(cowDTO);
        assertNotNull(result);
        assertEquals("COW-001", result.getTagNumber());
    }

    @Test
    void testCreateCowDuplicateTag() {
        when(cowRepository.findByTagNumber("COW-001")).thenReturn(Optional.of(cow1));
        assertThrows(DuplicateResourceException.class, () -> cowService.createCow(cowDTO));
    }

    @Test
    void testUpdateCowSuccess() {
        when(cowRepository.findById(1L)).thenReturn(Optional.of(cow1));
        when(cowRepository.save(any(Cow.class))).thenReturn(cow1);

        cowDTO.setWeight(new BigDecimal("610.00"));
        CowDTO result = cowService.updateCow(1L, cowDTO);
        assertNotNull(result);
    }

    @Test
    void testDeleteCow() {
        when(cowRepository.findById(1L)).thenReturn(Optional.of(cow1));
        doNothing().when(cowRepository).delete(cow1);
        cowService.deleteCow(1L);
        verify(cowRepository, times(1)).delete(cow1);
    }
}

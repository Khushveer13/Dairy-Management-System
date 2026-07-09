package com.dairy.service;

import com.dairy.dto.VaccinationDTO;
import com.dairy.exception.ResourceNotFoundException;
import com.dairy.model.Cow;
import com.dairy.model.Vaccination;
import com.dairy.repository.CowRepository;
import com.dairy.repository.VaccinationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class VaccinationServiceTest {

    @Mock
    private VaccinationRepository vaccinationRepository;

    @Mock
    private CowRepository cowRepository;

    @InjectMocks
    private VaccinationServiceImpl vaccinationService;

    private Cow cow;
    private Vaccination vaccination;
    private VaccinationDTO vaccinationDTO;

    @BeforeEach
    void setUp() {
        cow = Cow.builder()
                .id(1L)
                .tagNumber("COW-001")
                .breed("Brown Swiss")
                .dateOfBirth(LocalDate.of(2021, 5, 5))
                .status("ACTIVE")
                .build();

        vaccination = Vaccination.builder()
                .vaccineId(1L)
                .cow(cow)
                .vaccineName("Anthrax")
                .dateGiven(LocalDate.of(2026, 6, 1))
                .nextDue(LocalDate.of(2026, 6, 20))
                .build();

        vaccinationDTO = new VaccinationDTO();
        vaccinationDTO.setCowId(1L);
        vaccinationDTO.setVaccineName("Anthrax");
        vaccinationDTO.setDateGiven(LocalDate.of(2026, 6, 1));
        vaccinationDTO.setNextDue(LocalDate.of(2026, 6, 20));
    }

    @Test
    void testGetAllVaccinations() {
        when(vaccinationRepository.findAll()).thenReturn(Arrays.asList(vaccination));
        List<VaccinationDTO> result = vaccinationService.getAllVaccinations();
        assertEquals(1, result.size());
        assertEquals("Anthrax", result.get(0).getVaccineName());
    }

    @Test
    void testGetVaccinationByIdSuccess() {
        when(vaccinationRepository.findById(1L)).thenReturn(Optional.of(vaccination));
        VaccinationDTO result = vaccinationService.getVaccinationById(1L);
        assertNotNull(result);
        assertEquals("Anthrax", result.getVaccineName());
    }

    @Test
    void testGetOverdueVaccinations() {
        // Date is 2026-06-30 today, due date is 2026-06-20 (overdue)
        when(vaccinationRepository.findByNextDueBefore(any(LocalDate.class))).thenReturn(Arrays.asList(vaccination));
        List<VaccinationDTO> result = vaccinationService.getOverdueVaccinations();
        assertEquals(1, result.size());
        assertEquals("OVERDUE", result.get(0).getStatus());
    }

    @Test
    void testCreateVaccinationSuccess() {
        when(cowRepository.findById(1L)).thenReturn(Optional.of(cow));
        when(vaccinationRepository.save(any(Vaccination.class))).thenReturn(vaccination);

        VaccinationDTO result = vaccinationService.createVaccination(vaccinationDTO);
        assertNotNull(result);
        assertEquals("Anthrax", result.getVaccineName());
    }

    @Test
    void testDeleteVaccination() {
        when(vaccinationRepository.findById(1L)).thenReturn(Optional.of(vaccination));
        doNothing().when(vaccinationRepository).delete(vaccination);

        vaccinationService.deleteVaccination(1L);
        verify(vaccinationRepository, times(1)).delete(vaccination);
    }
}

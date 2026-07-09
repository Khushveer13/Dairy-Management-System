package com.dairy.service;

import com.dairy.dto.VaccinationDTO;
import java.util.List;

public interface VaccinationService {
    List<VaccinationDTO> getAllVaccinations();
    VaccinationDTO getVaccinationById(Long id);
    List<VaccinationDTO> getVaccinationsByCowId(Long cowId);
    List<VaccinationDTO> getUpcomingVaccinations();
    List<VaccinationDTO> getOverdueVaccinations();
    VaccinationDTO createVaccination(VaccinationDTO vaccinationDTO);
    VaccinationDTO updateVaccination(Long id, VaccinationDTO vaccinationDTO);
    void deleteVaccination(Long id);
}

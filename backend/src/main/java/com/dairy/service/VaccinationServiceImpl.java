package com.dairy.service;

import com.dairy.dto.VaccinationDTO;
import com.dairy.exception.ResourceNotFoundException;
import com.dairy.model.Cow;
import com.dairy.model.Vaccination;
import com.dairy.repository.CowRepository;
import com.dairy.repository.VaccinationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VaccinationServiceImpl implements VaccinationService {

    private final VaccinationRepository vaccinationRepository;
    private final CowRepository cowRepository;

    @Autowired
    public VaccinationServiceImpl(VaccinationRepository vaccinationRepository, CowRepository cowRepository) {
        this.vaccinationRepository = vaccinationRepository;
        this.cowRepository = cowRepository;
    }

    @Override
    public List<VaccinationDTO> getAllVaccinations() {
        return vaccinationRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public VaccinationDTO getVaccinationById(Long id) {
        Vaccination vaccination = vaccinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vaccination record not found with id: " + id));
        return convertToDTO(vaccination);
    }

    @Override
    public List<VaccinationDTO> getVaccinationsByCowId(Long cowId) {
        if (!cowRepository.existsById(cowId)) {
            throw new ResourceNotFoundException("Cow not found with id: " + cowId);
        }
        return vaccinationRepository.findByCowId(cowId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<VaccinationDTO> getUpcomingVaccinations() {
        return vaccinationRepository.findAll().stream()
                .map(this::convertToDTO)
                .filter(dto -> "UPCOMING".equals(dto.getStatus()))
                .collect(Collectors.toList());
    }

    @Override
    public List<VaccinationDTO> getOverdueVaccinations() {
        LocalDate today = LocalDate.now();
        return vaccinationRepository.findByNextDueBefore(today).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public VaccinationDTO createVaccination(VaccinationDTO vaccinationDTO) {
        Cow cow = cowRepository.findById(vaccinationDTO.getCowId())
                .orElseThrow(() -> new ResourceNotFoundException("Cow not found with id: " + vaccinationDTO.getCowId()));
        Vaccination vaccination = convertToEntity(vaccinationDTO, cow);
        Vaccination savedVaccination = vaccinationRepository.save(vaccination);
        return convertToDTO(savedVaccination);
    }

    @Override
    public VaccinationDTO updateVaccination(Long id, VaccinationDTO vaccinationDTO) {
        Vaccination existing = vaccinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vaccination record not found with id: " + id));

        if (!existing.getCow().getId().equals(vaccinationDTO.getCowId())) {
            Cow cow = cowRepository.findById(vaccinationDTO.getCowId())
                    .orElseThrow(() -> new ResourceNotFoundException("Cow not found with id: " + vaccinationDTO.getCowId()));
            existing.setCow(cow);
        }

        existing.setVaccineName(vaccinationDTO.getVaccineName());
        existing.setDateGiven(vaccinationDTO.getDateGiven());
        existing.setNextDue(vaccinationDTO.getNextDue());

        Vaccination updated = vaccinationRepository.save(existing);
        return convertToDTO(updated);
    }

    @Override
    public void deleteVaccination(Long id) {
        Vaccination vaccination = vaccinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vaccination record not found with id: " + id));
        vaccinationRepository.delete(vaccination);
    }

    private VaccinationDTO convertToDTO(Vaccination vaccination) {
        VaccinationDTO dto = new VaccinationDTO();
        dto.setVaccineId(vaccination.getVaccineId());
        dto.setCowId(vaccination.getCow().getId());
        dto.setCowTagNumber(vaccination.getCow().getTagNumber());
        dto.setVaccineName(vaccination.getVaccineName());
        dto.setDateGiven(vaccination.getDateGiven());
        dto.setNextDue(vaccination.getNextDue());

        LocalDate today = LocalDate.now();
        if (vaccination.getNextDue() == null) {
            dto.setStatus("COMPLETED");
        } else if (vaccination.getNextDue().isBefore(today)) {
            dto.setStatus("OVERDUE");
        } else {
            dto.setStatus("UPCOMING");
        }

        return dto;
    }

    private Vaccination convertToEntity(VaccinationDTO dto, Cow cow) {
        Vaccination vaccination = new Vaccination();
        vaccination.setVaccineId(dto.getVaccineId());
        vaccination.setCow(cow);
        vaccination.setVaccineName(dto.getVaccineName());
        vaccination.setDateGiven(dto.getDateGiven());
        vaccination.setNextDue(dto.getNextDue());
        return vaccination;
    }
}

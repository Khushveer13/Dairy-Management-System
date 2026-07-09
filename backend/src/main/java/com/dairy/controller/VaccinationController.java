package com.dairy.controller;

import com.dairy.dto.VaccinationDTO;
import com.dairy.service.VaccinationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/vaccinations")
@CrossOrigin(origins = "*")
public class VaccinationController {

    private final VaccinationService vaccinationService;

    @Autowired
    public VaccinationController(VaccinationService vaccinationService) {
        this.vaccinationService = vaccinationService;
    }

    @GetMapping
    public ResponseEntity<List<VaccinationDTO>> getAllVaccinations(@RequestParam(required = false) Long cowId) {
        if (cowId != null) {
            return ResponseEntity.ok(vaccinationService.getVaccinationsByCowId(cowId));
        }
        return ResponseEntity.ok(vaccinationService.getAllVaccinations());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VaccinationDTO> getVaccinationById(@PathVariable Long id) {
        return ResponseEntity.ok(vaccinationService.getVaccinationById(id));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<List<VaccinationDTO>> getUpcomingVaccinations() {
        return ResponseEntity.ok(vaccinationService.getUpcomingVaccinations());
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<VaccinationDTO>> getOverdueVaccinations() {
        return ResponseEntity.ok(vaccinationService.getOverdueVaccinations());
    }

    @PostMapping
    public ResponseEntity<VaccinationDTO> createVaccination(@RequestBody VaccinationDTO vaccinationDTO) {
        VaccinationDTO created = vaccinationService.createVaccination(vaccinationDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<VaccinationDTO> updateVaccination(
            @PathVariable Long id, @RequestBody VaccinationDTO vaccinationDTO) {
        return ResponseEntity.ok(vaccinationService.updateVaccination(id, vaccinationDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVaccination(@PathVariable Long id) {
        vaccinationService.deleteVaccination(id);
        return ResponseEntity.noContent().build();
    }
}

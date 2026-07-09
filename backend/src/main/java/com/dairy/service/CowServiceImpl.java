package com.dairy.service;

import com.dairy.dto.CowDTO;
import com.dairy.exception.DuplicateResourceException;
import com.dairy.exception.ResourceNotFoundException;
import com.dairy.model.Cow;
import com.dairy.repository.CowRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CowServiceImpl implements CowService {

    private final CowRepository cowRepository;

    @Autowired
    public CowServiceImpl(CowRepository cowRepository) {
        this.cowRepository = cowRepository;
    }

    @Override
    public List<CowDTO> getAllCows() {
        return cowRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CowDTO getCowById(Long id) {
        Cow cow = cowRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cow not found with id: " + id));
        return convertToDTO(cow);
    }



    @Override
    public CowDTO createCow(CowDTO cowDTO) {
        if (cowRepository.findByTagNumber(cowDTO.getTagNumber()).isPresent()) {
            throw new DuplicateResourceException("Cow with tag number " + cowDTO.getTagNumber() + " already exists.");
        }
        Cow cow = convertToEntity(cowDTO);
        if (cow.getStatus() == null) {
            cow.setStatus("ACTIVE");
        }
        Cow savedCow = cowRepository.save(cow);
        
        return convertToDTO(savedCow);
    }

    @Override
    public CowDTO updateCow(Long id, CowDTO cowDTO) {
        Cow existingCow = cowRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cow not found with id: " + id));

        if (!existingCow.getTagNumber().equals(cowDTO.getTagNumber())) {
            if (cowRepository.findByTagNumber(cowDTO.getTagNumber()).isPresent()) {
                throw new DuplicateResourceException("Cow with tag number " + cowDTO.getTagNumber() + " already exists.");
            }
            existingCow.setTagNumber(cowDTO.getTagNumber());
        }

        existingCow.setBreed(cowDTO.getBreed());
        existingCow.setDateOfBirth(cowDTO.getDateOfBirth());
        existingCow.setWeight(cowDTO.getWeight());
        existingCow.setPurchasePrice(cowDTO.getPurchasePrice());
        existingCow.setHealthStatus(cowDTO.getHealthStatus());
        if (cowDTO.getStatus() != null) {
            existingCow.setStatus(cowDTO.getStatus());
        }

        Cow updatedCow = cowRepository.save(existingCow);
        
        return convertToDTO(updatedCow);
    }
    @Override
    public void deleteCow(Long id) {
        Cow cow = cowRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cow not found with id: " + id));
        cowRepository.delete(cow);
    }

    private CowDTO convertToDTO(Cow cow) {
        CowDTO dto = new CowDTO();
        dto.setId(cow.getId());
        dto.setTagNumber(cow.getTagNumber());
        dto.setBreed(cow.getBreed());
        dto.setDateOfBirth(cow.getDateOfBirth());
        dto.setWeight(cow.getWeight());
        dto.setPurchasePrice(cow.getPurchasePrice());
        dto.setHealthStatus(cow.getHealthStatus());
        dto.setStatus(cow.getStatus());
        return dto;
    }

    private Cow convertToEntity(CowDTO dto) {
        Cow cow = new Cow();
        cow.setId(dto.getId());
        cow.setTagNumber(dto.getTagNumber());
        cow.setBreed(dto.getBreed());
        cow.setDateOfBirth(dto.getDateOfBirth());
        cow.setWeight(dto.getWeight());
        cow.setPurchasePrice(dto.getPurchasePrice());
        cow.setHealthStatus(dto.getHealthStatus());
        cow.setStatus(dto.getStatus());
        return cow;
    }
}

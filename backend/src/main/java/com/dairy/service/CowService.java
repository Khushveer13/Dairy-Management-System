package com.dairy.service;

import com.dairy.dto.CowDTO;
import java.util.List;

public interface CowService {
    List<CowDTO> getAllCows();
    CowDTO getCowById(Long id);
    CowDTO createCow(CowDTO cowDTO);
    CowDTO updateCow(Long id, CowDTO cowDTO);
    void deleteCow(Long id);
}

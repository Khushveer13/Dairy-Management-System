package com.dairy.controller;

import com.dairy.dto.CowDTO;
import com.dairy.service.CowService;
import com.dairy.service.QrCodeGeneratorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/cows")
@CrossOrigin(origins = "*")
public class CowController {

    private final CowService cowService;
    private final QrCodeGeneratorService qrCodeGeneratorService;

    @Autowired
    public CowController(CowService cowService, QrCodeGeneratorService qrCodeGeneratorService) {
        this.cowService = cowService;
        this.qrCodeGeneratorService = qrCodeGeneratorService;
    }

    @GetMapping
    public ResponseEntity<List<CowDTO>> getAllCows() {
        return ResponseEntity.ok(cowService.getAllCows());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CowDTO> getCowById(@PathVariable Long id) {
        return ResponseEntity.ok(cowService.getCowById(id));
    }

    @GetMapping(value = "/{id}/qr-code", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> getCowQrCode(@PathVariable Long id) {
        CowDTO cow = cowService.getCowById(id);
        String qrContent = "http://localhost:3000/cows/" + cow.getId();
        byte[] qrImage = qrCodeGeneratorService.generateQrCodeImage(qrContent, 250, 250);
        return ResponseEntity.ok(qrImage);
    }

    @PostMapping
    public ResponseEntity<CowDTO> createCow(@RequestBody CowDTO cowDTO) {
        CowDTO createdCow = cowService.createCow(cowDTO);
        return new ResponseEntity<>(createdCow, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CowDTO> updateCow(@PathVariable Long id, @RequestBody CowDTO cowDTO) {
        return ResponseEntity.ok(cowService.updateCow(id, cowDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCow(@PathVariable Long id) {
        cowService.deleteCow(id);
        return ResponseEntity.noContent().build();
    }
}

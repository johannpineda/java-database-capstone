package com.smartclinic.controller;

import com.smartclinic.dto.ApiResponse;
import com.smartclinic.entity.Prescription;
import com.smartclinic.repository.PrescriptionRepository;
import com.smartclinic.service.TokenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionRepository prescriptionRepository;
    private final TokenService tokenService;

    public PrescriptionController(PrescriptionRepository prescriptionRepository,
                                  TokenService tokenService) {
        this.prescriptionRepository = prescriptionRepository;
        this.tokenService = tokenService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Prescription>> savePrescription(
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody Prescription prescription) {

        String token = authorization.replace("Bearer ", "");
        if (!tokenService.isValid(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse<>(false, "Invalid or expired token", null));
        }

        Prescription saved = prescriptionRepository.save(prescription);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Prescription saved successfully", saved));
    }
}

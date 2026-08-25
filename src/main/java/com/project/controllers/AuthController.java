package com.smartclinic.controller;

import com.smartclinic.dto.ApiResponse;
import com.smartclinic.dto.LoginRequest;
import com.smartclinic.repository.PatientRepository;
import com.smartclinic.service.TokenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final PatientRepository patientRepository;
    private final TokenService tokenService;

    public AuthController(PatientRepository patientRepository, TokenService tokenService) {
        this.patientRepository = patientRepository;
        this.tokenService = tokenService;
    }

    @PostMapping("/patient/login")
    public ResponseEntity<ApiResponse<Map<String, String>>> patientLogin(
            @Valid @RequestBody LoginRequest request) {
        return patientRepository.findByEmail(request.email())
                .filter(p -> p.getPassword().equals(request.password()))
                .map(p -> ResponseEntity.ok(new ApiResponse<>(
                        true, "Login successful",
                        Map.of("token", tokenService.generateToken(p.getEmail())))))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new ApiResponse<>(false, "Invalid credentials", null)));
    }
}

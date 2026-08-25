package com.smartclinic.controller;

import com.smartclinic.dto.ApiResponse;
import com.smartclinic.entity.Doctor;
import com.smartclinic.service.DoctorService;
import com.smartclinic.service.TokenService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;
    private final TokenService tokenService;

    public DoctorController(DoctorService doctorService, TokenService tokenService) {
        this.doctorService = doctorService;
        this.tokenService = tokenService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Doctor>>> getAllDoctors(
            @RequestParam(required = false) String speciality) {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Doctors retrieved", doctorService.getDoctors(speciality)));
    }

    @GetMapping("/{doctorId}/availability")
    public ResponseEntity<ApiResponse<List<String>>> getAvailability(
            @PathVariable Long doctorId,
            @RequestParam LocalDate date,
            @RequestHeader("Authorization") String authorization) {

        String token = authorization.replace("Bearer ", "");
        if (!tokenService.isValid(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse<>(false, "Invalid or expired token", null));
        }

        return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Availability retrieved",
                doctorService.getAvailableTimeSlots(doctorId, date)));
    }
}

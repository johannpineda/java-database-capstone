package com.smartclinic.service;

import com.smartclinic.dto.ApiResponse;
import com.smartclinic.entity.Doctor;
import com.smartclinic.repository.AppointmentRepository;
import com.smartclinic.repository.DoctorRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final TokenService tokenService;

    public DoctorService(DoctorRepository doctorRepository,
                         AppointmentRepository appointmentRepository,
                         TokenService tokenService) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.tokenService = tokenService;
    }

    public List<String> getAvailableTimeSlots(Long doctorId, LocalDate date) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));

        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay().minusNanos(1);

        List<String> bookedTimes = appointmentRepository
                .findByDoctorIdAndAppointmentTimeBetween(doctorId, start, end)
                .stream()
                .map(a -> a.getAppointmentTime().toLocalTime().toString())
                .toList();

        List<String> available = new ArrayList<>(doctor.getAvailableTimes());
        available.removeAll(bookedTimes);
        return available;
    }

    public ApiResponse<String> validateDoctorLogin(String email, String password) {
        return doctorRepository.findByEmail(email)
                .filter(d -> d.getPassword().equals(password))
                .map(d -> new ApiResponse<>(true, "Login successful",
                        tokenService.generateToken(d.getEmail())))
                .orElseGet(() -> new ApiResponse<>(false, "Invalid credentials", null));
    }

    public List<Doctor> getDoctors(String speciality) {
        if (speciality == null || speciality.isBlank()) {
            return doctorRepository.findAll();
        }
        return doctorRepository.findBySpecialityIgnoreCase(speciality);
    }
}

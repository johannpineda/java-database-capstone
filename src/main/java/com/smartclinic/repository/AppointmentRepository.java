package com.smartclinic.repository;

import com.smartclinic.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByDoctorIdAndAppointmentTimeBetween(
            Long doctorId, LocalDateTime start, LocalDateTime end);
    List<Appointment> findByPatientIdOrderByAppointmentTimeDesc(Long patientId);
}

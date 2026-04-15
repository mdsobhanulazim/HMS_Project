package com.hospital.management.repository;

import com.hospital.management.entity.Appointment;
import org.springframework.transaction.annotation.Transactional;
import com.hospital.management.entity.Doctor;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.Query;
import com.hospital.management.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface AppointmentRepository
        extends JpaRepository<Appointment, Long> {

    List<Appointment> findByPatientOrderByAppointmentDateAsc(
        Patient patient);

    List<Appointment> findByPatientAndStatus(
        Patient patient, Appointment.Status status);
    
    @Query("SELECT a FROM Appointment a WHERE a.patient = :patient AND a.status = 'SCHEDULED' AND a.appointmentDate >= :today ORDER BY a.appointmentDate ASC")
    List<Appointment> findUpcomingByPatient(
        @org.springframework.data.repository.query.Param("patient") Patient patient,
        @org.springframework.data.repository.query.Param("today") LocalDate today);

    @Query("SELECT a FROM Appointment a WHERE a.patient = :patient AND a.status = 'SCHEDULED' AND (a.appointmentDate > :today OR (a.appointmentDate = :today AND a.appointmentTime > :now)) ORDER BY a.appointmentDate ASC, a.appointmentTime ASC")
    List<Appointment> findUpcomingByPatient(
        @Param("patient") Patient patient,
        @Param("today") LocalDate today,
        @Param("now") LocalTime now);
    
    @Query("SELECT a FROM Appointment a WHERE a.doctor = :doctor AND a.patient IS NOT NULL ORDER BY a.appointmentDate ASC")
    List<Appointment> findByDoctorOrderByAppointmentDateAsc(
        @Param("doctor") Doctor doctor);
    
    @Transactional
    void deleteByPatient(Patient patient);
}
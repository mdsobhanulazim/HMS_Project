package com.hospital.management.service;

import com.hospital.management.entity.Appointment;
import com.hospital.management.entity.Doctor;
import com.hospital.management.entity.Patient;
import com.hospital.management.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    public List<Appointment> getAppointmentsByPatient(
            Patient patient) {
        return appointmentRepository
            .findByPatientOrderByAppointmentDateAsc(patient);
    }

    public List<Appointment> getUpcomingAppointments(
            Patient patient) {
        return appointmentRepository
            .findUpcomingByPatient(patient,
                java.time.LocalDate.now(),
                java.time.LocalTime.now());
    }

    public Appointment save(Appointment appointment) {
        return appointmentRepository.save(appointment);
    }

    public void delete(Long id) {
        appointmentRepository.deleteById(id);
    }

    public Appointment findById(Long id) {
        return appointmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException(
                "Appointment not found"));
    }
    
    public List<Appointment> getAppointmentsByDoctor(
            Doctor doctor) {
        return appointmentRepository
            .findByDoctorOrderByAppointmentDateAsc(doctor);
    }
}
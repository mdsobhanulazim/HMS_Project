package com.hospital.management.repository;

import com.hospital.management.entity.Doctor;
import com.hospital.management.entity.Patient;
import com.hospital.management.entity.Treatment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface TreatmentRepository extends JpaRepository<Treatment, Long> {

    // SELECT * FROM treatments WHERE patient_id = ?
    List<Treatment> findByPatient(Patient patient);

    // SELECT * FROM treatments WHERE doctor_id = ?
    List<Treatment> findByDoctor(Doctor doctor);

    // Check if doctor already treated this patient
    boolean existsByPatientAndDoctor(Patient patient, Doctor doctor);
    
    // Delete all treatments for a specific patient
    // Called before discharging to avoid FK constraint
    @Transactional
    void deleteByPatient(Patient patient);
}
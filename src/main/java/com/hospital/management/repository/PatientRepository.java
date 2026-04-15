package com.hospital.management.repository;

import com.hospital.management.entity.Patient;
import org.springframework.data.jpa.repository.Query;
import com.hospital.management.entity.Team;
import com.hospital.management.entity.Ward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    // SELECT * FROM patients WHERE ward_id = ?
    List<Patient> findByWard(Ward ward);

    // SELECT * FROM patients WHERE team_id = ?
    List<Patient> findByTeam(Team team);

    // SELECT * FROM patients WHERE status = 'ADMITTED'
    List<Patient> findByStatus(Patient.Status status);

    // SELECT * FROM patients WHERE ward_id = ? AND status = 'ADMITTED'
    List<Patient> findByWardAndStatus(Ward ward, Patient.Status status);

    // COUNT how many admitted patients are in a ward
    // This is how we check if ward is full!
    long countByWardAndStatus(Ward ward, Patient.Status status);

    // SELECT * FROM patients WHERE patient_code = ?
    Optional<Patient> findByPatientCode(String patientCode);

    // Get the last patient code to generate next one
    Optional<Patient> findTopByOrderByIdDesc();

    @Query("SELECT p FROM Patient p WHERE p.id = :id")
    Optional<Patient> findPatientById(
        @org.springframework.data.repository.query.Param("id") Long id);
}
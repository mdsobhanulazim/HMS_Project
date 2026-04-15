package com.hospital.management.service;

import com.hospital.management.entity.Doctor;
import com.hospital.management.entity.Patient;
import com.hospital.management.entity.Treatment;
import com.hospital.management.repository.TreatmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TreatmentService {

    @Autowired
    private TreatmentRepository treatmentRepository;

    // Get all treatments for a specific patient
    public List<Treatment> getTreatmentsByPatient(Patient patient) {
        return treatmentRepository.findByPatient(patient);
    }

    // Get all treatments by a specific doctor
    public List<Treatment> getTreatmentsByDoctor(Doctor doctor) {
        return treatmentRepository.findByDoctor(doctor);
    }

    // Record a new treatment
    public Treatment recordTreatment(Patient patient, Doctor doctor) {

        // Step 1 - Check doctor belongs to patient's team
        if (!doctor.getTeam().getId()
                .equals(patient.getTeam().getId())) {
            throw new RuntimeException(
                "Doctor does not belong to patient's team! "
                + "Only doctors in the patient's team "
                + "can treat this patient.");
        }

        // Step 2 - Check if already recorded
        if (treatmentRepository
                .existsByPatientAndDoctor(patient, doctor)) {
            throw new RuntimeException(
                "Treatment already recorded for this "
                + "doctor and patient!");
        }

        // Step 3 - Create and save treatment record
        Treatment treatment = new Treatment();
        treatment.setPatient(patient);
        treatment.setDoctor(doctor);

        return treatmentRepository.save(treatment);
    }

    // Delete treatment record
    public void deleteTreatment(Long id) {
        treatmentRepository.deleteById(id);
    }
    
    public Treatment saveTreatment(Treatment treatment) {
        return treatmentRepository.save(treatment);
    }
}
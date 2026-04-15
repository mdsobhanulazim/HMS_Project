package com.hospital.management.service;

import com.hospital.management.entity.Doctor;
import com.hospital.management.entity.Patient;
import com.hospital.management.entity.Team;
import com.hospital.management.entity.Treatment;
import com.hospital.management.entity.Ward;
import com.hospital.management.entity.Bed;
import com.hospital.management.repository.PatientRepository;
import com.hospital.management.repository.TreatmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PatientService {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private WardService wardService;

    @Autowired
    private TreatmentRepository treatmentRepository;

    @Autowired
    private BedService bedService;
    
    @Autowired
    private com.hospital.management.repository
        .AppointmentRepository appointmentRepository;

    // Get all admitted patients
    public List<Patient> getAllAdmittedPatients() {
        return patientRepository
                .findByStatus(Patient.Status.ADMITTED);
    }

    // Get all patients in a specific ward
    public List<Patient> getPatientsByWard(Ward ward) {
        return patientRepository.findByWard(ward);
    }

    // Get all patients under a specific team
    public List<Patient> getPatientsByTeam(Team team) {
        return patientRepository.findByTeam(team);
    }

    // Find patient by id
    public Patient findById(Long id) {
        return patientRepository.findPatientById(id)
            .orElseThrow(() -> new RuntimeException(
                "Patient not found with id: " + id));
    }

    // Find patient by patient code e.g PAT001
    public Patient findByPatientCode(String patientCode) {
        return patientRepository.findByPatientCode(patientCode)
                .orElseThrow(() -> new RuntimeException(
                        "Patient not found with code: "
                        + patientCode));
    }

    // Auto generate next patient code
    // PAT001, PAT002, PAT003...
    public String generatePatientCode() {
        return patientRepository.findTopByOrderByIdDesc()
                .map(p -> {
                    int lastNumber = Integer.parseInt(
                        p.getPatientCode().substring(3));
                    return String.format("PAT%03d",
                        lastNumber + 1);
                })
                .orElse("PAT001");
    }

    // Admit new patient
    public Patient admitPatient(Patient patient) {

    	// Check ward gender matches patient gender
    	// MIXED wards accept both male and female patients
    	Ward.Gender wardGender = patient.getWard().getGender();
    	if (wardGender != Ward.Gender.MIXED &&
    	    !wardGender.name().equals(
    	        patient.getGender().name())) {
    	    throw new RuntimeException(
    	        "Patient gender does not match ward gender!");
    	}

        // Check if ward is full
        if (wardService.isWardFull(patient.getWard())) {
            throw new RuntimeException(
                "Ward is full! No available beds.");
        }

        // Auto generate patient code
        patient.setPatientCode(generatePatientCode());

        // Save patient first
        Patient saved = patientRepository.save(patient);

        // Add responsible doctor to treatments
        addDoctorToTreatments(saved,
            saved.getDoctor(), saved.getTeam());

        // Generate rooms and beds if not already done
        bedService.generateRoomsAndBeds(saved.getWard());

        // Assign a bed to the patient
        bedService.assignBed(saved, saved.getWard());

        return saved;
    }

    // Transfer patient to another ward and team
    public Patient transferPatient(Long patientId,
            Ward newWard, Team newTeam, Doctor newDoctor) {

        Patient patient = findById(patientId);
        boolean sameTeam = patient.getTeam().getId()
                .equals(newTeam.getId());

     // Check gender match for new ward
     // MIXED wards accept both genders
     if (newWard.getGender() != Ward.Gender.MIXED &&
         !newWard.getGender().name().equals(
             patient.getGender().name())) {
         throw new RuntimeException(
             "Patient gender does not match ward gender!");
     }

        // Check if new ward is full
        if (wardService.isWardFull(newWard)) {
            throw new RuntimeException(
                "Target ward is full! No available beds.");
        }

        // Release old bed before transfer
        bedService.releaseBed(patient);

        // Update ward, team and doctor
        patient.setWard(newWard);
        patient.setTeam(newTeam);
        patient.setDoctor(newDoctor);
        patient.setStatus(Patient.Status.ADMITTED);

        Patient saved = patientRepository.save(patient);

        // Generate rooms and beds for new ward
        // if not already done
        bedService.generateRoomsAndBeds(newWard);

        // Assign new bed in new ward
        bedService.assignBed(saved, newWard);

        if (sameTeam) {
            // Same team - keep treatments
            // just add new doctor if not already there
            addDoctorToTreatments(saved, newDoctor, newTeam);
        } else {
            // Different team - clear old treatments
            // fresh start with new doctor
            treatmentRepository.deleteByPatient(saved);
            addDoctorToTreatments(saved, newDoctor, newTeam);
        }

        return saved;
    }

    // Update patient details including team and doctor
    public Patient updatePatient(Long id, String firstName,
            String lastName, int age, String diagnosis,
            Team newTeam, Doctor newDoctor) {

        Patient patient = findById(id);
        boolean sameTeam = patient.getTeam().getId()
                .equals(newTeam.getId());

        // Update all fields
        patient.setFirstName(firstName);
        patient.setLastName(lastName);
        patient.setAge(age);
        patient.setDiagnosis(diagnosis);
        patient.setTeam(newTeam);
        patient.setDoctor(newDoctor);

        Patient saved = patientRepository.save(patient);

        if (sameTeam) {
            // Same team - keep treatments
            // just add new doctor if not already there
            addDoctorToTreatments(saved, newDoctor, newTeam);
        } else {
            // Different team - clear old treatments
            // fresh start with new doctor
            treatmentRepository.deleteByPatient(saved);
            addDoctorToTreatments(saved, newDoctor, newTeam);
        }

        return saved;
    }

    // Helper - adds doctor to treatments
    // If consultant selected only consultant added
    // If junior selected junior and consultant both added
    private void addDoctorToTreatments(Patient patient,
            Doctor doctor, Team team) {

        if (doctor == null) return;

        if (doctor.getRole() == Doctor.Role.CONSULTANT) {
            // Only add consultant
            if (!treatmentRepository
                    .existsByPatientAndDoctor(
                        patient, doctor)) {
                Treatment t = new Treatment();
                t.setPatient(patient);
                t.setDoctor(doctor);
                treatmentRepository.save(t);
            }
        } else {
            // Junior doctor - add junior first
            if (!treatmentRepository
                    .existsByPatientAndDoctor(
                        patient, doctor)) {
                Treatment t = new Treatment();
                t.setPatient(patient);
                t.setDoctor(doctor);
                treatmentRepository.save(t);
            }
            // Also auto add team consultant
            if (team.getConsultant() != null &&
                !treatmentRepository
                    .existsByPatientAndDoctor(
                        patient, team.getConsultant())) {
                Treatment t = new Treatment();
                t.setPatient(patient);
                t.setDoctor(team.getConsultant());
                treatmentRepository.save(t);
            }
        }
    }

    // Discharge patient - full delete
    // Release bed, delete treatments, delete patient
    public void dischargePatient(Long patientId) {
        Patient patient = findById(patientId);

        // Release bed first
        bedService.releaseBed(patient);

        // Delete all treatments for this patient
        treatmentRepository.deleteByPatient(patient);

        // Delete all appointments for this patient
        appointmentRepository.deleteByPatient(patient);

        // Delete the patient completely
        patientRepository.deleteById(patientId);
    }
    
 // Self register new patient
    public Patient selfRegister(String firstName,
            String lastName, String gender,
            String dateOfBirth, String phone,
            String email) {

        Patient patient = new Patient();
        patient.setFirstName(firstName);
        patient.setLastName(lastName);
        patient.setGender(Patient.Gender.valueOf(gender));
        patient.setDateOfBirth(dateOfBirth);
        patient.setPhone(phone);
        patient.setEmail(email);
        patient.setPatientCode(generatePatientCode());
        patient.setStatus(Patient.Status.SELF_REGISTERED);
        patient.setAdmissionDate(java.time.LocalDate.now());
        // Default values for non-null columns
        patient.setDiagnosis("Pending");
        patient.setAge(0);
        return patientRepository.save(patient);
    }
    
    public Patient savePatient(Patient patient) {
        return patientRepository.save(patient);
    }
    
    public List<Patient> getSelfRegisteredPatients() {
        return patientRepository.findByStatus(
            Patient.Status.SELF_REGISTERED);
    }
}
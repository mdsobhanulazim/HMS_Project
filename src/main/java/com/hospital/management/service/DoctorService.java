package com.hospital.management.service;
 
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.hospital.management.entity.Doctor;
import com.hospital.management.entity.Team;
import com.hospital.management.repository.DoctorRepository;
 
@Service
public class DoctorService {
 
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private com.hospital.management.repository
        .UserRepository userRepository;
    @Autowired
    private com.hospital.management.service.UserService userService;
    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
 
 
    // Get all doctors
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }
 
    // Find doctor by id
    public Doctor findById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Doctor not found with id: " + id));
    }
 
    // Find doctor by user_id - used after login
    public Doctor findByUserId(Long userId) {
        return doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException(
                        "Doctor not found for user id: "
                        + userId));
    }
 
    // Get all doctors in a specific team
    public List<Doctor> getDoctorsByTeam(Team team) {
        return doctorRepository.findByTeam(team);
    }
 
    // Save new doctor
    public Doctor saveDoctor(String fullName, String email,
            String phone, String specialty,
            Doctor.Role role, String grade) {
 
        if (doctorRepository.existsByEmail(email)) {
            throw new RuntimeException(
                "Doctor with this email already exists!");
        }
 
        Doctor doctor = new Doctor();
        doctor.setFullName(fullName);
        doctor.setEmail(email);
        doctor.setPhone(phone);
        doctor.setSpecialty(specialty);
        doctor.setRole(role);
        doctor.setGrade(grade);
 
        Doctor saved = doctorRepository.save(doctor);
 
        // Auto create user account
        String username = fullName
            .toLowerCase()
            .replaceAll("\\s+", "");
 
        com.hospital.management.entity.User user =
            new com.hospital.management.entity.User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode("123"));
        user.setRole(
            com.hospital.management.entity.User.Role.DOCTOR);
        user.setEnabled(true);
        user.setFirstLogin(true);
        com.hospital.management.entity.User savedUser =
            userService.saveUser(user);
 
        saved.setUser(savedUser);
        return doctorRepository.save(saved);
    }
 
    // Update existing doctor
    public Doctor updateDoctor(Long id, String fullName,
            String email, String phone, String specialty,
            Doctor.Role role, String grade) {
 
        Doctor doctor = findById(id);
        doctor.setFullName(fullName);
        doctor.setEmail(email);
        doctor.setPhone(phone);
        doctor.setSpecialty(specialty);
        doctor.setRole(role);
        doctor.setGrade(grade);
 
        Doctor saved = doctorRepository.save(doctor);
 
        // Auto update username when name changes
        if (saved.getUser() != null) {
            String newUsername = fullName
                .toLowerCase()
                .replaceAll("\\s+", "");
            saved.getUser().setUsername(newUsername);
            userRepository.save(saved.getUser());
        }
 
        return saved;
    }
 
    // Delete doctor by id
    public void deleteDoctor(Long id) {
        doctorRepository.deleteById(id);
    }
// Departments not suitable for patient self-booking
    private static final List<String> EXCLUDED_SPECIALTIES =
        List.of("Emergency Medicine", "Anaesthesia",
                "Radiology");
 
    public List<String> getAllSpecialties() {
        return doctorRepository.findAll()
            .stream()
            .map(Doctor::getSpecialty)
            .filter(s -> s != null && !s.isEmpty()
&& !EXCLUDED_SPECIALTIES.contains(s))
            .distinct()
            .sorted()
            .toList();
    }
 
    public List<Doctor> getConsultantsBySpecialty(
            String specialty) {
        return doctorRepository.findAll()
            .stream()
            .filter(d -> d.getRole() == Doctor.Role.CONSULTANT
&& specialty.equals(d.getSpecialty()))
            .toList();
    }
    public Doctor findByUsername(String username) {
        return doctorRepository.findAll()
            .stream()
            .filter(d -> d.getUser() != null
&& d.getUser().getUsername()
                    .equals(username))
            .findFirst()
            .orElseThrow(() -> new RuntimeException(
                "Doctor not found: " + username));
    }
}
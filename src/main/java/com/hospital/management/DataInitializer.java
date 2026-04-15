package com.hospital.management;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.hospital.management.entity.Admin;
import com.hospital.management.entity.Patient;
import com.hospital.management.entity.Team;
import com.hospital.management.entity.User;
import com.hospital.management.entity.Ward;
import com.hospital.management.repository.AdminRepository;
import com.hospital.management.repository.PatientRepository;
import com.hospital.management.repository.TeamRepository;
import com.hospital.management.repository.UserRepository;
import com.hospital.management.repository.WardRepository;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private UserRepository userRepository;
    @Autowired private AdminRepository adminRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private WardRepository wardRepository;
    @Autowired private PatientRepository patientRepository;
    @Autowired private TeamRepository teamRepository;

    @Override
    public void run(String... args) throws Exception {

        // Create admin if not exists
        if (userRepository
                .findByUsername("admin").isEmpty()) {
            User adminUser = new User();
            adminUser.setUsername("admin");
            adminUser.setPassword(
                passwordEncoder.encode("admin123"));
            adminUser.setRole(User.Role.ADMIN);
            adminUser.setEnabled(true);
            userRepository.save(adminUser);

            Admin admin = new Admin();
            admin.setFullName("System Administrator");
            admin.setEmail("admin@hospital.com");
            admin.setPhone("1234567890");
            admin.setUser(adminUser);
            adminRepository.save(admin);

            System.out.println(
                "✅ Admin account created!");
        } else {
            System.out.println(
                "✅ Admin account already exists!");
        }

        // Create wards if not exists
        if (wardRepository.count() == 0) {
            String[][] wards = {
                {"Male Orthopaedics Ward",
                 "Orthopaedics", "MALE"},
                {"Female Orthopaedics Ward",
                 "Orthopaedics", "FEMALE"},
                {"Male ICU", "ICU", "MALE"},
                {"Female ICU", "ICU", "FEMALE"},
                {"Male General Medicine Ward",
                 "General Medicine", "MALE"},
                {"Female General Medicine Ward",
                 "General Medicine", "FEMALE"},
                {"Male Surgery Ward",
                 "Surgery", "MALE"},
                {"Female Surgery Ward",
                 "Surgery", "FEMALE"},
                {"Paediatrics Ward",
                 "Paediatrics", "MIXED"},
                {"Male Cardiology Ward",
                 "Cardiology", "MALE"},
                {"Female Cardiology Ward",
                 "Cardiology", "FEMALE"},
                {"Male Neurology Ward",
                 "Neurology", "MALE"},
                {"Female Neurology Ward",
                 "Neurology", "FEMALE"},
                {"Male General Surgery Ward",
                 "General Surgery", "MALE"},
                {"Female General Surgery Ward",
                 "General Surgery", "FEMALE"},
                {"Male Oncology Ward",
                 "Oncology", "MALE"},
                {"Female Oncology Ward",
                 "Oncology", "FEMALE"},
                {"Gynaecology Ward",
                 "Gynaecology", "FEMALE"},
                {"Paediatrics Ward 2",
                 "Paediatrics", "MIXED"},
            };

            for (String[] w : wards) {
                Ward ward = new Ward();
                ward.setWardName(w[0]);
                ward.setWardType(w[1]);
                ward.setGender(
                    Ward.Gender.valueOf(w[2]));
                ward.setCapacity(10);
                wardRepository.save(ward);
            }
            System.out.println(
                "✅ Wards initialized!");
        } else {
            System.out.println(
                "✅ Wards already exist, skipping!");
        }

        // Fix patients with null team_id
        fixPatientTeams();
    }

    private void fixPatientTeams() {
        try {
            List<Patient> patients =
                patientRepository.findByStatus(
                    Patient.Status.ADMITTED);

            List<Team> teams =
                teamRepository.findAll();

            for (Patient p : patients) {
                if (p.getTeam() == null
                        && p.getDoctor() != null) {
                    teams.stream()
                        .filter(t ->
                            t.getConsultant() != null
                            && t.getConsultant().getId()
                                .equals(p.getDoctor()
                                    .getId()))
                        .findFirst()
                        .ifPresent(t -> {
                            p.setTeam(t);
                            patientRepository.save(p);
                            System.out.println(
                                "✅ Fixed team for: "
                                + p.getFirstName());
                        });
                }
            }
        } catch (Exception e) {
            System.out.println(
                "⚠️ Could not fix patient teams: "
                + e.getMessage());
        }
    }
}
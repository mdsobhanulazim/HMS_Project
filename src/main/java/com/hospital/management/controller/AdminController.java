package com.hospital.management.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hospital.management.entity.Admin;
import com.hospital.management.entity.Doctor;
import com.hospital.management.entity.Patient;
import com.hospital.management.entity.Team;
import com.hospital.management.entity.User;
import com.hospital.management.entity.Ward;
import com.hospital.management.repository.UserRepository;
import com.hospital.management.service.AdminService;
import com.hospital.management.service.BedService;
import com.hospital.management.service.DoctorService;
import com.hospital.management.service.PatientService;
import com.hospital.management.service.TeamService;
import com.hospital.management.service.TreatmentService;
import com.hospital.management.service.UserService;
import com.hospital.management.service.WardService;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private AdminService adminService;
    @Autowired private PatientService patientService;
    @Autowired private WardService wardService;
    @Autowired private TeamService teamService;
    @Autowired private DoctorService doctorService;
    @Autowired private TreatmentService treatmentService;
    @Autowired private BedService bedService;
    @Autowired private UserRepository userRepository;
    @Autowired private UserService userService;
    @Autowired private PasswordEncoder passwordEncoder;

    private Admin getLoggedInAdmin() {
        Authentication auth = SecurityContextHolder
            .getContext().getAuthentication();
        User user = userRepository
            .findByUsername(auth.getName())
            .orElseThrow(() -> new RuntimeException(
                "User not found"));
        return adminService.findByUserId(user.getId());
    }

    // ==================== DASHBOARD ====================

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Admin admin = getLoggedInAdmin();
        model.addAttribute("admin", admin);
        model.addAttribute("activePage", "dashboard");
        model.addAttribute("totalPatients",
            patientService.getAllAdmittedPatients().size());
        model.addAttribute("totalWards",
            wardService.getAllWards().size());
        model.addAttribute("totalDoctors",
            doctorService.getAllDoctors().size());
        model.addAttribute("totalTeams",
            teamService.getAllTeams().size());
        List<Patient> allPatients =
            patientService.getAllAdmittedPatients();
        List<Patient> recentAdmissions = allPatients
            .stream()
            .sorted((a, b) -> b.getAdmissionDate()
                .compareTo(a.getAdmissionDate()))
            .limit(5)
            .collect(java.util.stream.Collectors.toList());
        model.addAttribute("recentAdmissions",
            recentAdmissions);
        return "admin/dashboard";
    }

    // ==================== DOCTORS ====================

    @GetMapping("/doctors")
    public String doctorList(Model model) {
        Admin admin = getLoggedInAdmin();
        model.addAttribute("admin", admin);
        model.addAttribute("activePage", "doctors");
        model.addAttribute("doctors",
            doctorService.getAllDoctors());

        List<Team> allTeams = teamService.getAllTeams();
        model.addAttribute("teams", allTeams);

        // Build doctor team map for display
        Map<Long, String> doctorTeamMap = new HashMap<>();
        for (Team team : allTeams) {
            // Consultant linked via consultant_id
            if (team.getConsultant() != null) {
                doctorTeamMap.put(
                    team.getConsultant().getId(),
                    team.getTeamName());
            }
            // Juniors linked via team_doctors
            if (team.getDoctors() != null) {
                for (Doctor d : team.getDoctors()) {
                    doctorTeamMap.putIfAbsent(
                        d.getId(),
                        team.getTeamName());
                }
            }
        }
        model.addAttribute("doctorTeamMap",
            doctorTeamMap);
        return "admin/doctors";
    }

    @PostMapping("/doctors/add")
    public String addDoctor(
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam(required = false) String phone,
            @RequestParam String specialty,
            @RequestParam Doctor.Role role,
            @RequestParam(required = false) String grade,
            RedirectAttributes redirectAttributes) {
        try {
            String finalGrade = role ==
                Doctor.Role.CONSULTANT
                ? "Consultant" : grade;
            doctorService.saveDoctor(fullName, email,
                phone, specialty, role, finalGrade);
            redirectAttributes.addFlashAttribute(
                "success", "Doctor added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                "error", e.getMessage());
        }
        return "redirect:/admin/doctors";
    }

    @PostMapping("/doctors/{id}/update")
    public String updateDoctor(
            @PathVariable Long id,
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam(required = false) String phone,
            @RequestParam String specialty,
            @RequestParam Doctor.Role role,
            @RequestParam(required = false) String grade,
            RedirectAttributes redirectAttributes) {
        try {
            String finalGrade = role ==
                Doctor.Role.CONSULTANT
                ? "Consultant" : grade;
            doctorService.updateDoctor(id, fullName,
                email, phone, specialty, role, finalGrade);
            redirectAttributes.addFlashAttribute(
                "success", "Doctor updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                "error", e.getMessage());
        }
        return "redirect:/admin/doctors";
    }

    @PostMapping("/doctors/{id}/delete")
    public String deleteDoctor(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        try {
            doctorService.deleteDoctor(id);
            redirectAttributes.addFlashAttribute(
                "success", "Doctor deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                "error", e.getMessage());
        }
        return "redirect:/admin/doctors";
    }

    // ==================== PATIENTS ====================

    @GetMapping("/patients")
    public String patientList(Model model) {
        Admin admin = getLoggedInAdmin();
        model.addAttribute("admin", admin);
        model.addAttribute("activePage", "patients");
        List<Patient> allPatients =
            new java.util.ArrayList<>();
        allPatients.addAll(
            patientService.getAllAdmittedPatients());
        allPatients.addAll(
            patientService.getSelfRegisteredPatients());
        model.addAttribute("patients", allPatients);
        model.addAttribute("wards",
            wardService.getAllWards());
        model.addAttribute("doctors",
            doctorService.getAllDoctors());
        return "admin/patients";
    }

    @GetMapping("/patients/admit-existing/{id}")
    public String admitExistingPatient(
            @PathVariable Long id, Model model) {
        Admin admin = getLoggedInAdmin();
        Patient patient = patientService.findById(id);
        model.addAttribute("admin", admin);
        model.addAttribute("activePage", "patients");
        model.addAttribute("patient", patient);
        model.addAttribute("teams",
            teamService.getAllTeams());
        model.addAttribute("isExisting", true);
        return "admin/admit-patient";
    }

    @PostMapping("/patients/admit-existing/{id}")
    public String admitExistingPatientPost(
            @PathVariable Long id,
            @RequestParam Long wardId,
            @RequestParam Long teamId,
            @RequestParam Long doctorId,
            @RequestParam String diagnosis,
            @RequestParam(required = false,
                defaultValue = "0") int age,
            RedirectAttributes redirectAttributes) {
        try {
            Patient patient =
                patientService.findById(id);
            Ward ward = wardService.findById(wardId);
            Team team = teamService.findById(teamId);
            Doctor doctor =
                doctorService.findById(doctorId);

            patient.setWard(ward);
            patient.setTeam(team);
            if (team.getConsultant() != null) {
                patient.setDoctor(
                    team.getConsultant());
            } else {
                patient.setDoctor(doctor);
            }
            patient.setDiagnosis(diagnosis);
            if (age > 0) patient.setAge(age);
            patient.setStatus(
                Patient.Status.ADMITTED);
            patient.setAdmissionDate(
                java.time.LocalDate.now());

            if (patient.getUser() != null) {
                User existingUser = patient.getUser();
                existingUser.setEnabled(true);
                existingUser.setRole(User.Role.PATIENT);
                userService.saveUser(existingUser);
            } else {
                User user = new User();
                user.setUsername(
                    patient.getPatientCode());
                user.setPassword(
                    passwordEncoder.encode("123"));
                user.setRole(User.Role.PATIENT);
                user.setEnabled(true);
                user.setFirstLogin(false);
                User savedUser =
                    userService.saveUser(user);
                patient.setUser(savedUser);
            }

            patientService.savePatient(patient);
            Patient saved =
                patientService.findById(id);
            bedService.generateRoomsAndBeds(ward);
            bedService.assignBed(saved, ward);

            redirectAttributes.addFlashAttribute(
                "success",
                "Patient "
                + saved.getFirstName()
                + " admitted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                "error", e.getMessage());
        }
        return "redirect:/admin/patients";
    }

    @GetMapping("/patients/admit")
    public String admitPatientForm(Model model) {
        Admin admin = getLoggedInAdmin();
        model.addAttribute("admin", admin);
        model.addAttribute("activePage", "patients");
        model.addAttribute("patient", new Patient());
        model.addAttribute("nextPatientCode",
            patientService.generatePatientCode());
        model.addAttribute("teams",
            teamService.getAllTeams());
        model.addAttribute("isExisting", false);
        return "admin/admit-patient";
    }

    @GetMapping("/patients/doctors-by-team/{teamId}")
    @ResponseBody
    public List<Map<String, Object>> getDoctorsByTeam(
            @PathVariable Long teamId) {
        return teamService.getDoctorsByTeam(teamId)
            .stream()
            .map(d -> {
                Map<String, Object> map =
                    new HashMap<>();
                map.put("id", d.getId());
                map.put("fullName", d.getFullName());
                map.put("role", d.getRole().name());
                map.put("grade", d.getGrade());
                return map;
            })
            .toList();
    }

    @GetMapping("/patients/wards-by-gender/{gender}")
    @ResponseBody
    public List<Map<String, Object>> getWardsByGender(
            @PathVariable String gender) {
        Ward.Gender wardGender = Ward.Gender.valueOf(
            gender.toUpperCase());
        List<Ward> matchingWards = wardService
            .getWardsByGender(wardGender);
        List<Ward> mixedWards = wardService
            .getWardsByGender(Ward.Gender.MIXED);
        List<Ward> allWards =
            new java.util.ArrayList<>();
        allWards.addAll(matchingWards);
        allWards.addAll(mixedWards);
        return allWards.stream()
            .map(w -> {
                Map<String, Object> map =
                    new HashMap<>();
                map.put("id", w.getId());
                map.put("wardName", w.getWardName());
                map.put("gender",
                    w.getGender().name());
                return map;
            })
            .toList();
    }

    @GetMapping("/patients/ward-status/{wardId}")
    @ResponseBody
    public String getWardStatus(
            @PathVariable Long wardId) {
        Ward ward = wardService.findById(wardId);
        if (wardService.isWardFull(ward)) {
            return "FULL";
        }
        return "Available: "
            + wardService.getAvailableSpace(ward)
            + " beds";
    }

    @PostMapping("/patients/admit")
    public String admitPatient(
            @ModelAttribute Patient patient,
            @RequestParam Long wardId,
            @RequestParam Long teamId,
            @RequestParam Long doctorId,
            RedirectAttributes redirectAttributes) {
        try {
            Ward ward = wardService.findById(wardId);
            Team team = teamService.findById(teamId);
            Doctor doctor =
                doctorService.findById(doctorId);
            patient.setWard(ward);
            patient.setTeam(team);
            if (team.getConsultant() != null) {
                patient.setDoctor(
                    team.getConsultant());
            } else {
                patient.setDoctor(doctor);
            }

            Patient admitted =
                patientService.admitPatient(patient);

            User user = new User();
            user.setUsername(
                admitted.getPatientCode());
            user.setPassword(
                passwordEncoder.encode("123"));
            user.setRole(User.Role.PATIENT);
            user.setEnabled(true);
            user.setFirstLogin(true);
            User savedUser = userService.saveUser(user);

            admitted.setUser(savedUser);
            patientService.savePatient(admitted);

            redirectAttributes.addFlashAttribute(
                "success",
                "Patient admitted! Login: "
                + admitted.getPatientCode()
                + " / Password: 123");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                "error", e.getMessage());
            return "redirect:/admin/patients/admit";
        }
        return "redirect:/admin/patients";
    }

    @GetMapping("/patients/{id}")
    public String viewPatient(
            @PathVariable Long id, Model model) {
        Admin admin = getLoggedInAdmin();
        Patient patient = patientService.findById(id);
        model.addAttribute("admin", admin);
        model.addAttribute("activePage", "patients");
        model.addAttribute("patient", patient);
        model.addAttribute("treatments",
            treatmentService
                .getTreatmentsByPatient(patient));
        if (patient.getGender() != null) {
            Ward.Gender wardGender =
                Ward.Gender.valueOf(
                    patient.getGender().name());
            model.addAttribute("availableWards",
                wardService
                    .getWardsByGender(wardGender));
        } else {
            model.addAttribute("availableWards",
                wardService.getAllWards());
        }
        model.addAttribute("teams",
            teamService.getAllTeams());
        return "admin/patient-details";
    }

    @GetMapping("/patients/{id}/update")
    public String updatePatientForm(
            @PathVariable Long id, Model model) {
        Admin admin = getLoggedInAdmin();
        Patient patient = patientService.findById(id);
        model.addAttribute("admin", admin);
        model.addAttribute("activePage", "patients");
        model.addAttribute("patient", patient);
        model.addAttribute("teams",
            teamService.getAllTeams());
        model.addAttribute("doctors",
            teamService.getDoctorsByTeam(
                patient.getTeam().getId()));
        return "admin/update-patient";
    }

    @PostMapping("/patients/{id}/update")
    public String updatePatient(
            @PathVariable Long id,
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam int age,
            @RequestParam String diagnosis,
            @RequestParam Long teamId,
            @RequestParam Long doctorId,
            RedirectAttributes redirectAttributes) {
        try {
            Team team = teamService.findById(teamId);
            Doctor doctor =
                doctorService.findById(doctorId);
            patientService.updatePatient(id,
                firstName, lastName, age,
                diagnosis, team, doctor);
            redirectAttributes.addFlashAttribute(
                "success",
                "Patient updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                "error", e.getMessage());
        }
        return "redirect:/admin/patients/" + id;
    }

    @PostMapping("/patients/{id}/transfer")
    public String transferPatient(
            @PathVariable Long id,
            @RequestParam Long newWardId,
            @RequestParam Long newTeamId,
            @RequestParam Long newDoctorId,
            RedirectAttributes redirectAttributes) {
        try {
            Ward newWard =
                wardService.findById(newWardId);
            Team newTeam =
                teamService.findById(newTeamId);
            Doctor newDoctor =
                doctorService.findById(newDoctorId);
            patientService.transferPatient(
                id, newWard, newTeam, newDoctor);
            redirectAttributes.addFlashAttribute(
                "success",
                "Patient transferred successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                "error", e.getMessage());
        }
        return "redirect:/admin/patients/" + id;
    }

    @PostMapping("/patients/{id}/discharge")
    public String dischargePatient(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        try {
            patientService.dischargePatient(id);
            redirectAttributes.addFlashAttribute(
                "success",
                "Patient discharged successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                "error", e.getMessage());
        }
        return "redirect:/admin/patients";
    }

    // ==================== TEAMS ====================

    @GetMapping("/teams")
    public String teamList(Model model) {
        Admin admin = getLoggedInAdmin();
        model.addAttribute("admin", admin);
        model.addAttribute("activePage", "teams");
        model.addAttribute("teams",
            teamService.getAllTeamsAsDTO());
        model.addAttribute("allWards",
            wardService.getAllWards());
        return "admin/teams";
    }

    @PostMapping("/teams/add")
    public String addTeam(
            @RequestParam String teamName,
            @RequestParam String teamCode,
            @RequestParam String specialty,
            @RequestParam(required = false)
                List<Long> consultantIds,
            @RequestParam(required = false)
                List<Long> juniorDoctorIds,
            @RequestParam(required = false)
                List<Long> wardIds,
            RedirectAttributes redirectAttributes) {
        try {
            List<Ward> wards = new ArrayList<>();
            if (wardIds != null) {
                for (Long wardId : wardIds) {
                    wards.add(
                        wardService.findById(wardId));
                }
            }
            teamService.saveTeam(teamName, teamCode,
                specialty, consultantIds,
                juniorDoctorIds, wards);
            redirectAttributes.addFlashAttribute(
                "success",
                "Team created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                "error", e.getMessage());
        }
        return "redirect:/admin/teams";
    }

    @GetMapping("/teams/{id}/edit")
    public String editTeamForm(
            @PathVariable Long id, Model model) {
        Admin admin = getLoggedInAdmin();
        model.addAttribute("admin", admin);
        model.addAttribute("activePage", "teams");
        model.addAttribute("teams",
            teamService.getAllTeamsAsDTO());
        model.addAttribute("editTeam",
            teamService.findById(id));
        model.addAttribute("allWards",
            wardService.getAllWards());
        return "admin/teams";
    }

    @PostMapping("/teams/{id}/edit")
    public String editTeam(
            @PathVariable Long id,
            @RequestParam String specialty,
            @RequestParam(required = false)
                Long consultantId,
            @RequestParam(required = false)
                List<Long> juniorDoctorIds,
            @RequestParam(required = false)
                List<Long> wardIds,
            RedirectAttributes redirectAttributes) {
        try {
            List<Ward> wards = new ArrayList<>();
            if (wardIds != null) {
                for (Long wardId : wardIds) {
                    wards.add(
                        wardService.findById(wardId));
                }
            }
            teamService.updateTeam(id, specialty,
                consultantId, juniorDoctorIds, wards);
            redirectAttributes.addFlashAttribute(
                "success",
                "Team updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                "error", e.getMessage());
        }
        return "redirect:/admin/teams";
    }

    @PostMapping("/teams/{id}/delete")
    public String deleteTeam(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        try {
            teamService.deleteTeam(id);
            redirectAttributes.addFlashAttribute(
                "success",
                "Team deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                "error", e.getMessage());
        }
        return "redirect:/admin/teams";
    }

    @PostMapping("/teams/add-doctor")
    public String addDoctorToTeam(
            @RequestParam Long doctorId,
            @RequestParam Long teamId,
            RedirectAttributes redirectAttributes) {
        try {
            teamService.addDoctorToTeam(
                doctorId, teamId);
            redirectAttributes.addFlashAttribute(
                "success",
                "Doctor added to team successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                "error", e.getMessage());
        }
        return "redirect:/admin/teams";
    }

    @PostMapping("/teams/remove-doctor/{doctorId}")
    public String removeDoctorFromTeam(
            @PathVariable Long doctorId,
            @RequestParam Long teamId,
            RedirectAttributes redirectAttributes) {
        try {
            teamService.removeDoctorFromTeam(
                doctorId, teamId);
            redirectAttributes.addFlashAttribute(
                "success",
                "Doctor removed from team!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                "error", e.getMessage());
        }
        return "redirect:/admin/teams";
    }

    // ==================== TEAM AJAX ====================

    @GetMapping("/teams/consultants-by-specialty/{specialty}")
    @ResponseBody
    public List<Map<String, Object>>
            getConsultantsBySpecialty(
            @PathVariable String specialty) {
        return teamService
            .getConsultantsBySpecialty(specialty)
            .stream()
            .map(d -> {
                Map<String, Object> map =
                    new HashMap<>();
                map.put("id", d.getId());
                map.put("fullName", d.getFullName());
                return map;
            })
            .toList();
    }

    @GetMapping("/teams/juniors-by-specialty/{specialty}")
    @ResponseBody
    public List<Map<String, Object>>
            getJuniorsBySpecialty(
            @PathVariable String specialty) {
        return teamService
            .getJuniorDoctorsBySpecialty(specialty)
            .stream()
            .map(d -> {
                Map<String, Object> map =
                    new HashMap<>();
                map.put("id", d.getId());
                map.put("fullName", d.getFullName());
                map.put("grade", d.getGrade());
                return map;
            })
            .toList();
    }

    // ==================== WARDS ====================

    @GetMapping("/wards")
    public String wardList(Model model) {
        Admin admin = getLoggedInAdmin();
        List<Ward> wards = wardService.getAllWards();
        for (Ward ward : wards) {
            bedService.generateRoomsAndBeds(ward);
        }
        long totalBeds = 0;
        long occupiedBeds = 0;
        for (Ward ward : wards) {
            totalBeds +=
                bedService.getTotalBeds(ward);
            occupiedBeds +=
                bedService.getOccupiedBeds(ward);
        }
        model.addAttribute("admin", admin);
        model.addAttribute("activePage", "wards");
        model.addAttribute("wards", wards);
        model.addAttribute("totalBeds", totalBeds);
        model.addAttribute("occupiedBeds", occupiedBeds);
        model.addAttribute("availableBeds",
            totalBeds - occupiedBeds);
        return "admin/wards";
    }

    @GetMapping("/wards/{wardId}/rooms")
    @ResponseBody
    public List<Map<String, Object>> getRoomsForWard(
            @PathVariable Long wardId) {
        Ward ward = wardService.findById(wardId);
        bedService.generateRoomsAndBeds(ward);
        return bedService.getRoomsByWard(ward).stream()
            .map(room -> {
                Map<String, Object> roomMap =
                    new HashMap<>();
                roomMap.put("id", room.getId());
                roomMap.put("roomNumber",
                    room.getRoomNumber());
                List<Map<String, Object>> beds =
                    bedService.getBedsByRoom(room)
                        .stream()
                        .map(bed -> {
                            Map<String, Object> bedMap =
                                new HashMap<>();
                            bedMap.put("id",
                                bed.getId());
                            bedMap.put("bedName",
                                bed.getBedName());
                            bedMap.put("occupied",
                                bed.isOccupied());
                            if (bed.getPatient()
                                    != null) {
                                bedMap.put(
                                    "patientName",
                                    bed.getPatient()
                                        .getFirstName()
                                    + " "
                                    + bed.getPatient()
                                        .getLastName());
                                bedMap.put(
                                    "patientCode",
                                    bed.getPatient()
                                        .getPatientCode());
                            }
                            return bedMap;
                        })
                        .toList();
                roomMap.put("beds", beds);
                return roomMap;
            })
            .toList();
    }

    // ==================== REPORTS ====================

    @GetMapping("/reports")
    public String reports(Model model) {
        Admin admin = getLoggedInAdmin();
        model.addAttribute("admin", admin);
        model.addAttribute("activePage", "reports");
        model.addAttribute("wards",
            wardService.getAllWards());
        model.addAttribute("teams",
            teamService.getAllTeams());
        model.addAttribute("patients",
            patientService.getAllAdmittedPatients());
        return "admin/reports";
    }

    @GetMapping("/reports/ward-patients")
    @ResponseBody
    public List<Map<String, Object>> wardPatientsReport(
            @RequestParam Long wardId) {
        Ward ward = wardService.findById(wardId);
        return patientService.getPatientsByWard(ward)
            .stream()
            .filter(p -> p.getStatus() ==
                Patient.Status.ADMITTED)
            .map(p -> {
                Map<String, Object> map =
                    new HashMap<>();
                map.put("patientCode",
                    p.getPatientCode());
                map.put("name", p.getFirstName()
                    + " " + p.getLastName());
                map.put("age", p.getAge());
                map.put("gender",
                    p.getGender().name());
                map.put("diagnosis",
                    p.getDiagnosis());
                map.put("team",
                    p.getTeam() != null
                    ? p.getTeam().getTeamName()
                    : "N/A");
                map.put("admissionDate",
                    p.getAdmissionDate().toString());
                return map;
            })
            .toList();
    }

    @GetMapping("/reports/team-summary")
    @ResponseBody
    public Map<String, Object> teamSummaryReport(
            @RequestParam Long teamId) {
        Team team = teamService.findById(teamId);
        List<Patient> patients =
            patientService.getPatientsByTeam(team)
            .stream()
            .filter(p -> p.getStatus() ==
                Patient.Status.ADMITTED)
            .toList();

        int totalTreatments = 0;
        List<Map<String, Object>> patientData =
            new java.util.ArrayList<>();

        for (Patient p : patients) {
            List<com.hospital.management.entity
                    .Treatment> treatments =
                treatmentService
                    .getTreatmentsByPatient(p);
            totalTreatments += treatments.size();
            Map<String, Object> pm = new HashMap<>();
            pm.put("patientCode",
                p.getPatientCode());
            pm.put("name", p.getFirstName()
                + " " + p.getLastName());
            pm.put("diagnosis", p.getDiagnosis());
            pm.put("ward", p.getWard() != null
                ? p.getWard().getWardName() : "N/A");
            pm.put("treatments", treatments.size());
            patientData.add(pm);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("teamName", team.getTeamName());
        result.put("patientCount", patients.size());
        result.put("treatmentCount", totalTreatments);
        result.put("patients", patientData);
        return result;
    }

    @GetMapping("/reports/doctor-treatment")
    @ResponseBody
    public Map<String, Object> doctorTreatmentReport(
            @RequestParam Long patientId) {
        Patient patient =
            patientService.findById(patientId);
        List<com.hospital.management.entity
                .Treatment> treatments =
            treatmentService
                .getTreatmentsByPatient(patient);

        List<Map<String, Object>> doctorData =
            treatments.stream()
                .filter(t -> t.getDoctor() != null)
                .map(t -> {
                    Doctor d = t.getDoctor();
                    Map<String, Object> dm =
                        new HashMap<>();
                    dm.put("doctorName",
                        d.getFullName());
                    dm.put("grade",
                        d.getGrade() != null
                        ? d.getGrade() : "N/A");
                    dm.put("specialty",
                        d.getSpecialty() != null
                        ? d.getSpecialty() : "N/A");
                    dm.put("treatments", 1);
                    return dm;
                })
                .toList();

        Map<String, Object> result = new HashMap<>();
        result.put("patientName",
            patient.getFirstName()
            + " " + patient.getLastName());
        result.put("patientCode",
            patient.getPatientCode());
        result.put("doctors", doctorData);
        return result;
    }

    // ==================== RESET PASSWORD ====================

    @PostMapping("/reset-password")
    public String resetPassword(
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            RedirectAttributes redirectAttributes) {
        try {
            Authentication auth =
                SecurityContextHolder
                    .getContext().getAuthentication();
            User user = userRepository
                .findByUsername(auth.getName())
                .orElseThrow(() ->
                    new RuntimeException(
                        "User not found"));

            if (!passwordEncoder.matches(
                    currentPassword,
                    user.getPassword())) {
                redirectAttributes.addFlashAttribute(
                    "passwordError",
                    "Current password is incorrect!");
                return "redirect:/admin/dashboard";
            }

            user.setPassword(passwordEncoder
                .encode(newPassword));
            userService.saveUser(user);

            redirectAttributes.addFlashAttribute(
                "passwordSuccess",
                "Password updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                "passwordError", e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }
}
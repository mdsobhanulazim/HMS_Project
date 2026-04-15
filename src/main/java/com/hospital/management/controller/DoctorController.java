package com.hospital.management.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hospital.management.entity.Appointment;
import com.hospital.management.entity.Doctor;
import com.hospital.management.entity.Patient;
import com.hospital.management.entity.Treatment;
import com.hospital.management.entity.User;
import com.hospital.management.repository.UserRepository;
import com.hospital.management.service.AppointmentService;
import com.hospital.management.service.DoctorService;
import com.hospital.management.service.PatientService;
import com.hospital.management.service.TeamService;
import com.hospital.management.service.TreatmentService;
import com.hospital.management.service.UserService;
import com.hospital.management.service.WardService;

@Controller
@RequestMapping("/doctor")
public class DoctorController {

    @Autowired private DoctorService doctorService;
    @Autowired private PatientService patientService;
    @Autowired private TreatmentService treatmentService;
    @Autowired private TeamService teamService;
    @Autowired private WardService wardService;
    @Autowired private AppointmentService appointmentService;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private UserService userService;

    // Get logged in doctor
    private Doctor getLoggedInDoctor(Authentication auth) {
        return doctorService.findByUsername(auth.getName());
    }

    // Dashboard
    @GetMapping("/dashboard")
    public String dashboard(Model model,
            Authentication auth) {
        try {
            Doctor doctor = getLoggedInDoctor(auth);
            model.addAttribute("doctor", doctor);
            model.addAttribute("activePage", "dashboard");

            List<Patient> myPatients = new ArrayList<>();
            try {
                myPatients = getMyPatients(doctor);
            } catch (Exception e) {
                // ignore
            }
            model.addAttribute("totalPatients",
                myPatients.size());

            long totalWards = 0;
            try {
                totalWards = wardService.getAllWards().size();
            } catch (Exception e) { }
            model.addAttribute("totalWards", totalWards);

            long totalTeams = 0;
            try {
                totalTeams = doctor.getTeams() != null
                    ? doctor.getTeams().size() : 0;
            } catch (Exception e) { }
            model.addAttribute("totalTeams", totalTeams);

            long todayTreatments = 0;
            try {
                todayTreatments = myPatients.stream()
                    .flatMap(p -> treatmentService
                        .getTreatmentsByPatient(p).stream())
                    .filter(t -> t.getTreatmentDate() != null
                        && t.getTreatmentDate()
                            .equals(LocalDate.now()))
                    .count();
            } catch (Exception e) { }
            model.addAttribute("todayTreatments",
                todayTreatments);

            List<Treatment> recentActivity = new ArrayList<>();
            try {
                recentActivity = myPatients.stream()
                    .flatMap(p -> treatmentService
                        .getTreatmentsByPatient(p).stream())
                    .filter(t -> t.getNotes() != null
                        && !t.getNotes().isEmpty())
                    .sorted((a, b) -> b.getTreatedDate()
                        .compareTo(a.getTreatedDate()))
                    .limit(5)
                    .collect(Collectors.toList());
            } catch (Exception e) { }
            model.addAttribute("recentActivity",
                recentActivity);

            List<Patient> patientOverview = new ArrayList<>();
            try {
                patientOverview = myPatients.stream()
                    .limit(3)
                    .collect(Collectors.toList());
            } catch (Exception e) { }
            model.addAttribute("patientOverview",
                patientOverview);

            return "doctor/dashboard";

        } catch (Exception e) {
            return "redirect:/logout";
        }
    }

    // Appointments
    @GetMapping("/appointments")
    public String appointments(Model model,
            Authentication auth) {
        try {
            Doctor doctor = getLoggedInDoctor(auth);
            model.addAttribute("doctor", doctor);
            model.addAttribute("activePage", "appointments");

            List<Appointment> appointments = new ArrayList<>();
            try {
                appointments = appointmentService
                    .getAppointmentsByDoctor(doctor);
                // Filter out appointments with null patients
                appointments = appointments.stream()
                    .filter(a -> a.getPatient() != null)
                    .collect(Collectors.toList());
            } catch (Exception e) { }

            model.addAttribute("appointments", appointments);
            return "doctor/appointments";
        } catch (Exception e) {
            return "redirect:/doctor/dashboard";
        }
    }

    // My Patients
    @GetMapping("/my-patients")
    public String myPatients(Model model,
            Authentication auth) {
        Doctor doctor = getLoggedInDoctor(auth);
        model.addAttribute("doctor", doctor);
        model.addAttribute("activePage", "mypatients");
        model.addAttribute("patients",
            getMyPatients(doctor));
        return "doctor/my-patients";
    }

    // All Patients (consultant only)
    @GetMapping("/all-patients")
    public String allPatients(Model model,
            Authentication auth) {
        Doctor doctor = getLoggedInDoctor(auth);
        if (doctor.getRole() != Doctor.Role.CONSULTANT) {
            return "redirect:/doctor/dashboard";
        }
        model.addAttribute("doctor", doctor);
        model.addAttribute("activePage", "allpatients");
        model.addAttribute("patients",
            patientService.getAllAdmittedPatients());
        return "doctor/all-patients";
    }

    // Teams
    @GetMapping("/teams")
    public String teams(Model model,
            Authentication auth) {
        try {
            Doctor doctor = getLoggedInDoctor(auth);
            model.addAttribute("doctor", doctor);
            model.addAttribute("activePage", "teams");

            List<Object> teams = new ArrayList<>();
            try {
                teams = new ArrayList<>(
                    teamService.getAllTeamsAsDTO());
            } catch (Exception e) { }
            model.addAttribute("teams", teams);

            return "doctor/teams";
        } catch (Exception e) {
            return "redirect:/doctor/dashboard";
        }
    }

    // Reports (consultant only)
    @GetMapping("/reports")
    public String reports(Model model,
            Authentication auth) {
        Doctor doctor = getLoggedInDoctor(auth);
        if (doctor.getRole() != Doctor.Role.CONSULTANT) {
            return "redirect:/doctor/dashboard";
        }
        model.addAttribute("doctor", doctor);
        model.addAttribute("activePage", "reports");
        model.addAttribute("wards",
            wardService.getAllWards());
        model.addAttribute("teams",
            teamService.getAllTeams());
        model.addAttribute("patients",
            patientService.getAllAdmittedPatients());
        return "doctor/reports";
    }

    // Confirm Treatment
    @Transactional
    @PostMapping("/patients/{id}/confirm-treatment")
    public String confirmTreatment(
            @PathVariable Long id,
            @RequestParam String treatmentDate,
            @RequestParam String notes,
            @RequestParam(required = false)
                String medications,
            @RequestParam(required = false)
                String additionalInstructions,
            Authentication auth,
            RedirectAttributes redirectAttributes) {
        try {
            Patient patient =
                patientService.findById(id);
            Doctor doctor = getLoggedInDoctor(auth);

            // Find existing treatment or create new
            List<Treatment> treatments =
                treatmentService
                    .getTreatmentsByPatient(patient);
            Treatment treatment = treatments.stream()
                .filter(t -> t.getDoctor().getId()
                    .equals(doctor.getId()))
                .findFirst()
                .orElseGet(() -> {
                    Treatment t = new Treatment();
                    t.setPatient(patient);
                    t.setDoctor(doctor);
                    return t;
                });

            treatment.setNotes(notes);
            treatment.setMedications(medications);
            treatment.setAdditionalInstructions(
                additionalInstructions);
            treatment.setTreatmentDate(
                LocalDate.parse(treatmentDate));
            treatmentService.saveTreatment(treatment);

            redirectAttributes.addFlashAttribute(
                "success",
                "Treatment confirmed successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                "error", "Error: " + e.getMessage());
            e.printStackTrace(); // ADD THIS
        }
        return "redirect:/doctor/my-patients";
    }

    // Decline Treatment
    @PostMapping("/patients/{id}/decline-treatment")
    public String declineTreatment(
            @PathVariable Long id,
            @RequestParam String reason,
            Authentication auth,
            RedirectAttributes redirectAttributes) {
        try {
            Patient patient =
                patientService.findById(id);
            Doctor doctor = getLoggedInDoctor(auth);

            // Add decline note to treatment
            List<Treatment> treatments =
                treatmentService
                    .getTreatmentsByPatient(patient);
            Treatment treatment = treatments.stream()
                .filter(t -> t.getDoctor().getId()
                    .equals(doctor.getId()))
                .findFirst()
                .orElseGet(() -> {
                    Treatment t = new Treatment();
                    t.setPatient(patient);
                    t.setDoctor(doctor);
                    return t;
                });

            treatment.setNotes(
                "DECLINED: " + reason);
            treatment.setTreatmentDate(
                LocalDate.now());
            treatmentService.saveTreatment(treatment);

            redirectAttributes.addFlashAttribute(
                "success",
                "Treatment declined. Admin notified!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                "error", e.getMessage());
        }
        return "redirect:/doctor/my-patients";
    }

    // Reset Password
    @PostMapping("/reset-password")
    public String resetPassword(
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            Authentication auth,
            RedirectAttributes redirectAttributes) {
        try {
            User user = userRepository
                .findByUsername(auth.getName())
                .orElseThrow();

            if (!passwordEncoder.matches(
                    currentPassword,
                    user.getPassword())) {
                redirectAttributes.addFlashAttribute(
                    "passwordError",
                    "Current password is incorrect!");
                return "redirect:/doctor/dashboard";
            }

            user.setPassword(
                passwordEncoder.encode(newPassword));
            user.setFirstLogin(false);
            userService.saveUser(user);

            redirectAttributes.addFlashAttribute(
                "passwordSuccess",
                "Password updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                "passwordError", e.getMessage());
        }
        return "redirect:/doctor/dashboard";
    }

    // Helper - get patients based on role
    private List<Patient> getMyPatients(Doctor doctor) {
    if (doctor.getRole() ==
            Doctor.Role.CONSULTANT) {
        return patientService
            .getAllAdmittedPatients()
            .stream()
            .filter(p -> {
                // Check by team
                if (p.getTeam() != null) {
                    List<Long> myTeamIds =
                        teamService.getAllTeams()
                        .stream()
                        .filter(t ->
                            t.getConsultant() != null
                            && t.getConsultant().getId()
                                .equals(doctor.getId()))
                        .map(t -> t.getId())
                        .collect(Collectors.toList());
                    return myTeamIds.contains(
                        p.getTeam().getId());
                }
                // Fallback - check by doctor directly
                return p.getDoctor() != null
                    && p.getDoctor().getId()
                        .equals(doctor.getId());
            })
            .collect(Collectors.toList());
    } else {
        return patientService
            .getAllAdmittedPatients()
            .stream()
            .filter(p -> p.getDoctor() != null
                && p.getDoctor().getId()
                    .equals(doctor.getId()))
            .collect(Collectors.toList());
    }
}
    
    @GetMapping("/patients/{id}")
    public String viewPatient(
            @PathVariable Long id,
            Model model,
            Authentication auth) {
        Doctor doctor = getLoggedInDoctor(auth);
        Patient patient = patientService.findById(id);
        model.addAttribute("doctor", doctor);
        model.addAttribute("patient", patient);
        model.addAttribute("treatments",
            treatmentService
                .getTreatmentsByPatient(patient));
        model.addAttribute("activePage", "mypatients");
        return "doctor/patient-details";
    }
}
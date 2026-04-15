package com.hospital.management.controller;

import com.hospital.management.entity.Appointment;

import com.hospital.management.entity.Patient;
import com.hospital.management.entity.Treatment;
import com.hospital.management.entity.User;
import com.hospital.management.service.AppointmentService;
import com.hospital.management.service.PatientService;
import com.hospital.management.service.TreatmentService;
import com.hospital.management.service.UserService;
import com.hospital.management.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import com.hospital.management.entity.Appointment;
import com.hospital.management.entity.Doctor;
import com.hospital.management.service.DoctorService;
import org.springframework.web.bind.annotation.ResponseBody;
import java.util.HashMap;
import java.util.Map;



@Controller
@RequestMapping("/patient")
public class PatientController {

    @Autowired private PatientService patientService;
    @Autowired private UserService userService;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private AppointmentService appointmentService;
    @Autowired private TreatmentService treatmentService;
    @Autowired private UserRepository userRepository;
    @Autowired private DoctorService doctorService;

    // Helper to get logged in patient
    private Patient getLoggedInPatient(
            Authentication auth) {
        return patientService.findByPatientCode(
            auth.getName());
    }

    // Show registration page
    @GetMapping("/register")
    public String registerPage() {
        return "patient-register";
    }

    // Handle registration
    @PostMapping("/register")
    public String register(
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam String gender,
            @RequestParam String dateOfBirth,
            @RequestParam String phone,
            @RequestParam(required = false) String email,
            org.springframework.ui.Model model) {
        try {
            Patient patient = patientService
                .selfRegister(firstName, lastName,
                    gender, dateOfBirth, phone, email);

            User user = new User();
            user.setUsername(patient.getPatientCode());
            user.setPassword(passwordEncoder.encode("123"));
            user.setRole(User.Role.PATIENT);
            user.setEnabled(true);
            user.setFirstLogin(true);
            User savedUser = userService.saveUser(user);

            patient.setUser(savedUser);
            patientService.savePatient(patient);

            model.addAttribute("mrn",
                patient.getPatientCode());
            return "patient-register";

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "patient-register";
        }
    }

    // Patient dashboard
    @GetMapping("/dashboard")
    public String dashboard(Model model,
            Authentication auth) {
        try {
            Patient patient = getLoggedInPatient(auth);

            // Check if first login — force password change
            User user = userRepository
                .findByUsername(auth.getName())
                .orElseThrow();
            if (user.isFirstLogin()) {
                model.addAttribute("patient", patient);
                return "patient/change-password";
            }

            // Get upcoming appointments
            List<Appointment> upcoming =
                appointmentService
                    .getUpcomingAppointments(patient);

            // Get recent treatments as activity
            List<Treatment> recentActivity =
                treatmentService
                    .getTreatmentsByPatient(patient);

            model.addAttribute("patient", patient);
            model.addAttribute("upcoming", upcoming);
            model.addAttribute("recentActivity",
                recentActivity);
            model.addAttribute("activePage", "dashboard");
            return "patient/dashboard";

        } catch (Exception e) {
            return "redirect:/logout";
        }
    }

    // Force password change
    @PostMapping("/change-password")
    public String changePassword(
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            Authentication auth,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            if (!newPassword.equals(confirmPassword)) {
                Patient patient = getLoggedInPatient(auth);
                model.addAttribute("patient", patient);
                model.addAttribute("error",
                    "Passwords do not match!");
                return "patient/change-password";
            }

            User user = userRepository
                .findByUsername(auth.getName())
                .orElseThrow();
            user.setPassword(
                passwordEncoder.encode(newPassword));
            user.setFirstLogin(false);
            userService.saveUser(user);

            return "redirect:/patient/dashboard";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                "error", e.getMessage());
            return "redirect:/patient/dashboard";
        }
    }
    
 // My Appointments
    @GetMapping("/appointments")
    public String appointments(Model model,
            Authentication auth) {
        try {
            Patient patient = getLoggedInPatient(auth);
            List<Appointment> appointments =
                appointmentService
                    .getAppointmentsByPatient(patient);
            model.addAttribute("patient", patient);
            model.addAttribute("appointments", appointments);
            model.addAttribute("activePage", "appointments");

            // Get consultants grouped by specialty
            // for appointment booking
            model.addAttribute("specialties",
                doctorService.getAllSpecialties());
            return "patient/appointments";
        } catch (Exception e) {
            return "redirect:/logout";
        }
    }

    // Book appointment
    @PostMapping("/appointments/book")
    public String bookAppointment(
            @RequestParam String title,
            @RequestParam String appointmentDate,
            @RequestParam String appointmentTime,
            @RequestParam Long doctorId,
            @RequestParam(required = false) String notes,
            Authentication auth,
            RedirectAttributes redirectAttributes) {
        try {
            Patient patient = getLoggedInPatient(auth);
            Doctor doctor = doctorService.findById(doctorId);

            Appointment apt = new Appointment();
            apt.setPatient(patient);
            apt.setDoctor(doctor);
            apt.setTitle(title);
            apt.setAppointmentDate(
                java.time.LocalDate.parse(appointmentDate));
            apt.setAppointmentTime(
                java.time.LocalTime.parse(appointmentTime));
            apt.setNotes(notes);
            apt.setStatus(Appointment.Status.SCHEDULED);
            appointmentService.save(apt);

            redirectAttributes.addFlashAttribute(
                "success",
                "Appointment booked successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                "error", e.getMessage());
        }
        return "redirect:/patient/appointments";
    }

    // Cancel appointment
    @PostMapping("/appointments/{id}/cancel")
    public String cancelAppointment(
            @PathVariable Long id,
            Authentication auth,
            RedirectAttributes redirectAttributes) {
        try {
            Appointment apt = appointmentService.findById(id);
            apt.setStatus(Appointment.Status.CANCELLED);
            appointmentService.save(apt);
            redirectAttributes.addFlashAttribute(
                "success", "Appointment cancelled!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                "error", e.getMessage());
        }
        return "redirect:/patient/appointments";
    }

    // Get doctors by specialty AJAX
    @GetMapping("/appointments/doctors-by-specialty/{specialty}")
    @ResponseBody
    public List<Map<String, Object>> getDoctorsBySpecialty(
            @PathVariable String specialty) {
        return doctorService
            .getConsultantsBySpecialty(specialty)
            .stream()
            .map(d -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", d.getId());
                map.put("fullName", d.getFullName());
                return map;
            })
            .toList();
    }

    // My Care Team
    @GetMapping("/care-team")
    public String careTeam(Model model,
            Authentication auth) {
        try {
            Patient patient = getLoggedInPatient(auth);
            model.addAttribute("patient", patient);
            model.addAttribute("activePage", "careteam");

            // Only show care team if admitted
            if (patient.getStatus() ==
                    Patient.Status.ADMITTED
                    && patient.getTeam() != null) {
                model.addAttribute("treatments",
                    treatmentService
                        .getTreatmentsByPatient(patient));
            }
            return "patient/care-team";
        } catch (Exception e) {
            return "redirect:/logout";
        }
    }

    // My Diagnosis
    @GetMapping("/diagnosis")
    public String diagnosis(Model model,
            Authentication auth) {
        try {
            Patient patient = getLoggedInPatient(auth);
            model.addAttribute("patient", patient);
            model.addAttribute("activePage", "diagnosis");

            if (patient.getStatus() ==
                    Patient.Status.ADMITTED) {
                model.addAttribute("treatments",
                    treatmentService
                        .getTreatmentsByPatient(patient));
            }
            return "patient/diagnosis";
        } catch (Exception e) {
            return "redirect:/logout";
        }
    }
}
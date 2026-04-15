package com.hospital.management.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.hospital.management.entity.User;
import com.hospital.management.repository.UserRepository;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;
    
 // Show role selection page first
    @GetMapping("/")
    public String home(
            @RequestParam(required = false) String logout,
            Model model) {
        if (logout != null) {
            model.addAttribute("logoutSuccess", true);
        }
        return "role-select";
    }

 // Show login page with role
    @GetMapping("/login")
    public String loginPage(
            @RequestParam(required = false) String role,
            Model model) {
        model.addAttribute("role", role);
        return "login";
    }

    // After login redirect to correct dashboard
    // based on role
    @GetMapping("/dashboard")
    public String dashboard() {

        // Get currently logged in user
        Authentication auth = SecurityContextHolder
                .getContext()
                .getAuthentication();

        // Find user in database
        User user = userRepository
                .findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException(
                        "User not found"));

        // Redirect based on role
        switch (user.getRole()) {
            case ADMIN:
                return "redirect:/admin/dashboard";
            case DOCTOR:
                return "redirect:/doctor/dashboard";
            case PATIENT:
                return "redirect:/patient/dashboard";
            default:
                return "redirect:/login?error=true";
        }
    }
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/generate-hash")
    @ResponseBody
    public String generateHash() {
        return passwordEncoder.encode("123");
    }
}
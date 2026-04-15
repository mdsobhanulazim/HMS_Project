package com.hospital.management.service;

import com.hospital.management.entity.Admin;
import com.hospital.management.entity.User;
import com.hospital.management.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    @Autowired
    private AdminRepository adminRepository;

    // Find admin profile by user_id
    public Admin findByUserId(Long userId) {
        return adminRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException(
                        "Admin not found for user id: " + userId));
    }

    // Save admin profile to database
    public Admin saveAdmin(Admin admin) {
        return adminRepository.save(admin);
    }

    // Get admin by id
    public Admin findById(Long id) {
        return adminRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Admin not found with id: " + id));
    }
}
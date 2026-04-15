package com.hospital.management.service;

import com.hospital.management.entity.Patient;
import com.hospital.management.entity.Ward;
import com.hospital.management.repository.PatientRepository;
import com.hospital.management.repository.WardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class WardService {

    @Autowired
    private WardRepository wardRepository;

    @Autowired
    private PatientRepository patientRepository;

    // Get all wards
    public List<Ward> getAllWards() {
        return wardRepository.findAll();
    }

    // Get wards by gender - used when admitting patient
    public List<Ward> getWardsByGender(Ward.Gender gender) {
        return wardRepository.findByGender(gender);
    }

    // Check if ward has available space
    public boolean isWardFull(Ward ward) {
        long admittedCount = patientRepository
                .countByWardAndStatus(ward, Patient.Status.ADMITTED);
        return admittedCount >= ward.getCapacity();
    }

    // Get available space in ward
    public int getAvailableSpace(Ward ward) {
        long admittedCount = patientRepository
                .countByWardAndStatus(ward, Patient.Status.ADMITTED);
        return (int)(ward.getCapacity() - admittedCount);
    }

    // Save new ward
    public Ward saveWard(Ward ward) {
        if (wardRepository.existsByWardName(ward.getWardName())) {
            throw new RuntimeException(
                "Ward with this name already exists!");
        }
        return wardRepository.save(ward);
    }

    // Find ward by id
    public Ward findById(Long id) {
        return wardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Ward not found with id: " + id));
    }
}
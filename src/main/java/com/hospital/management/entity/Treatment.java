package com.hospital.management.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "treatments")
public class Treatment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(length = 500)
    private String notes;

    @Column
    private java.time.LocalDate treatmentDate;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(nullable = false)
    private LocalDateTime treatedDate;

    @PrePersist
    public void prePersist() {
        this.treatedDate = LocalDateTime.now();
    }
    
    @Column(length = 500)
    private String medications;

    @Column(length = 500)
    private String additionalInstructions;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }

    public Doctor getDoctor() { return doctor; }
    public void setDoctor(Doctor doctor) { this.doctor = doctor; }

    public LocalDateTime getTreatedDate() { return treatedDate; }
    public void setTreatedDate(LocalDateTime treatedDate) { this.treatedDate = treatedDate; }
    
    public String getNotes() { return notes; }
    public void setNotes(String n) { this.notes = n; }
    public java.time.LocalDate getTreatmentDate() { return treatmentDate; }
    public void setTreatmentDate(java.time.LocalDate d) { this.treatmentDate = d; }
    public String getMedications() { return medications; }
    public void setMedications(String m) { this.medications = m; }
    public String getAdditionalInstructions() { return additionalInstructions; }
    public void setAdditionalInstructions(String a) { this.additionalInstructions = a; }
}
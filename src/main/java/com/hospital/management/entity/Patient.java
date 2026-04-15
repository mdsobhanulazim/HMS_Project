package com.hospital.management.entity;
 
import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
 
@Entity
@Table(name = "patients")
public class Patient {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    @Column(nullable = false, unique = true, length = 20)
    private String patientCode;
 
    @Column(nullable = false, length = 50)
    private String firstName;
 
    @Column(nullable = false, length = 50)
    private String lastName;
 
    @Column(nullable = false)
    private int age;
 
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;
 
    @Column(nullable = true, length = 255)
    private String diagnosis;
 
    @Column(nullable = true)
    private LocalDate admissionDate;
 
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.ADMITTED;
    @Column(name = "phone")
    private String phone;
 
    @Column(name = "email")
    private String email;
 
    @Column(name = "date_of_birth")
    private String dateOfBirth;
 
    // Add to User entity link
    @OneToOne
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;
 
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "ward_id", nullable = true)
    private Ward ward;
 
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "team_id", nullable = true)
    private Team team;
 
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "consultant_id", nullable = true)
    private Doctor doctor;
 
    // NEW - bed assignment
    @JsonIgnore
    @OneToOne(mappedBy = "patient",
              fetch = FetchType.LAZY)
    private Bed bed;
 
    @JsonIgnore
    @OneToMany(mappedBy = "patient",
               cascade = CascadeType.ALL)
    private List<Treatment> treatments;
    @PrePersist
    public void prePersist() {
        if (this.admissionDate == null) {
            this.admissionDate = LocalDate.now();
        }
    }
 
    public enum Gender { MALE, FEMALE }
// Add to Status enum
    public enum Status {
        ADMITTED, DISCHARGED, SELF_REGISTERED
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPatientCode() { return patientCode; }
    public void setPatientCode(String p) { this.patientCode = p; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String f) { this.firstName = f; }
    public String getLastName() { return lastName; }
    public void setLastName(String l) { this.lastName = l; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public Gender getGender() { return gender; }
    public void setGender(Gender g) { this.gender = g; }
    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String d) { this.diagnosis = d; }
    public LocalDate getAdmissionDate() { return admissionDate; }
    public void setAdmissionDate(LocalDate a) { this.admissionDate = a; }
    public Status getStatus() { return status; }
    public void setStatus(Status s) { this.status = s; }
    public Ward getWard() { return ward; }
    public void setWard(Ward ward) { this.ward = ward; }
    public Team getTeam() { return team; }
    public void setTeam(Team team) { this.team = team; }
    public Doctor getDoctor() { return doctor; }
    public void setDoctor(Doctor d) { this.doctor = d; }
    public Bed getBed() { return bed; }
    public void setBed(Bed bed) { this.bed = bed; }
    public List<Treatment> getTreatments() { return treatments; }
    public void setTreatments(List<Treatment> t) { this.treatments = t; }
	public String getPhone() {
		return phone;
	}
	public void setPhone(String phone) {
		this.phone = phone;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getDateOfBirth() {
		return dateOfBirth;
	}
	public void setDateOfBirth(String dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
	}
	public User getUser() {
		return user;
	}
	public void setUser(User user) {
		this.user = user;
	}
}
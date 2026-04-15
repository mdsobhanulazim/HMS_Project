package com.hospital.management.entity;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "teams")
public class Team {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String teamName;

    @Column(nullable = false, unique = true, length = 20)
    private String teamCode;

    @Column(length = 100)
    private String specialty;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consultant_id")
    private Doctor consultant;

    // Changed from OneToMany to ManyToMany
    // Creates team_doctors join table
    @JsonIgnore
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "team_doctors",
        joinColumns = @JoinColumn(name = "team_id"),
        inverseJoinColumns = @JoinColumn(name = "doctor_id")
    )
    private List<Doctor> doctors = new ArrayList<>();

    // ManyToMany with wards
    @JsonIgnore
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "team_wards",
        joinColumns = @JoinColumn(name = "team_id"),
        inverseJoinColumns = @JoinColumn(name = "ward_id")
    )
    private List<Ward> wards = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTeamName() { return teamName; }
    public void setTeamName(String n) { this.teamName = n; }
    public String getTeamCode() { return teamCode; }
    public void setTeamCode(String c) { this.teamCode = c; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String s) { this.specialty = s; }
    public Doctor getConsultant() { return consultant; }
    public void setConsultant(Doctor c) { this.consultant = c; }
    public List<Doctor> getDoctors() { return doctors; }
    public void setDoctors(List<Doctor> d) { this.doctors = d; }
    public List<Ward> getWards() { return wards; }
    public void setWards(List<Ward> w) { this.wards = w; }
}
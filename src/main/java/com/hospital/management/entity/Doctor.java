package com.hospital.management.entity;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;

@Entity
@Table(name = "doctors")
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(length = 15)
    private String phone;

    @Column(length = 100)
    private String specialty;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(length = 50)
    private String grade;

    // Keep for backward compatibility
    // Used only for consultant reference
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;

    // NEW - ManyToMany for multiple team membership
    @JsonIgnore
    @ManyToMany(mappedBy = "doctors",
                fetch = FetchType.LAZY)
    private List<Team> teams;

    @JsonIgnore
    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    public enum Role {
        CONSULTANT, JUNIOR
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String n) { this.fullName = n; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String s) { this.specialty = s; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    public Team getTeam() { return team; }
    public void setTeam(Team team) { this.team = team; }
    public List<Team> getTeams() { return teams; }
    public void setTeams(List<Team> teams) { this.teams = teams; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
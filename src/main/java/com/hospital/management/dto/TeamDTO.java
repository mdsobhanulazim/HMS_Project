package com.hospital.management.dto;

import java.util.List;

public class TeamDTO {
    private Long id;
    private String teamName;
    private String teamCode;
    private String specialty;
    private String consultantName;
    private Long consultantId;
    private List<DoctorDTO> juniorDoctors;
    private List<WardDTO> wards;
    private List<Long> wardIds;
    private List<Long> juniorIds;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }
    public String getTeamCode() { return teamCode; }
    public void setTeamCode(String teamCode) { this.teamCode = teamCode; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public String getConsultantName() { return consultantName; }
    public void setConsultantName(String consultantName) { this.consultantName = consultantName; }
    public Long getConsultantId() { return consultantId; }
    public void setConsultantId(Long consultantId) { this.consultantId = consultantId; }
    public List<DoctorDTO> getJuniorDoctors() { return juniorDoctors; }
    public void setJuniorDoctors(List<DoctorDTO> juniorDoctors) { this.juniorDoctors = juniorDoctors; }
    public List<WardDTO> getWards() { return wards; }
    public void setWards(List<WardDTO> wards) { this.wards = wards; }
    public List<Long> getWardIds() { return wardIds; }
    public void setWardIds(List<Long> wardIds) { this.wardIds = wardIds; }
    public List<Long> getJuniorIds() { return juniorIds; }
    public void setJuniorIds(List<Long> juniorIds) { this.juniorIds = juniorIds; }

    // Inner DTO classes
    public static class DoctorDTO {
        private Long id;
        private String fullName;
        private String grade;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getGrade() { return grade; }
        public void setGrade(String grade) { this.grade = grade; }
    }

    public static class WardDTO {
        private Long id;
        private String wardName;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getWardName() { return wardName; }
        public void setWardName(String wardName) { this.wardName = wardName; }
    }
}
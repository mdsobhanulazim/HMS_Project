package com.hospital.management.service;

import com.hospital.management.dto.TeamDTO;
import com.hospital.management.entity.Doctor;
import com.hospital.management.entity.Team;
import com.hospital.management.entity.Ward;
import com.hospital.management.repository.DoctorRepository;
import com.hospital.management.repository.TeamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TeamService {

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    // Get all teams
    public List<Team> getAllTeams() {
        return teamRepository.findAll();
    }

    // Find team by id
    public Team findById(Long id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                    "Team not found with id: " + id));
    }

    // Find team by team code
    public Team findByTeamCode(String teamCode) {
        return teamRepository.findByTeamCode(teamCode)
                .orElseThrow(() -> new RuntimeException(
                    "Team not found with code: " + teamCode));
    }

    // Get all doctors in a team - uses ManyToMany
    public List<Doctor> getDoctorsByTeam(Long teamId) {
        Team team = findById(teamId);
        return team.getDoctors();
    }

    // Get consultant of a team
    public Doctor getConsultantByTeam(Long teamId) {
        Team team = findById(teamId);
        if (team.getConsultant() == null) {
            throw new RuntimeException(
                "No consultant found for team: "
                + team.getTeamName());
        }
        return team.getConsultant();
    }

    // Get consultants filtered by specialty
    public List<Doctor> getConsultantsBySpecialty(
            String specialty) {
        if (specialty == null || specialty.isBlank()) {
            return List.of();
        }
        return doctorRepository.findAll().stream()
                .filter(d -> d.getRole() ==
                    Doctor.Role.CONSULTANT
                    && specialty.equals(d.getSpecialty()))
                .collect(Collectors.toList());
    }

    // Get junior doctors filtered by specialty
    public List<Doctor> getJuniorDoctorsBySpecialty(
            String specialty) {
        if (specialty == null || specialty.isBlank()) {
            return List.of();
        }
        return doctorRepository.findAll().stream()
                .filter(d -> d.getRole() ==
                    Doctor.Role.JUNIOR
                    && specialty.equals(d.getSpecialty()))
                .collect(Collectors.toList());
    }

    // Create new team
    @Transactional
    public Team saveTeam(String teamName, String teamCode,
            String specialty, List<Long> consultantIds,
            List<Long> juniorDoctorIds, List<Ward> wards) {

        if (teamRepository.existsByTeamName(teamName)) {
            throw new RuntimeException(
                "Team with this name already exists!");
        }

        Team team = new Team();
        team.setTeamName(teamName);
        team.setTeamCode(teamCode);
        team.setSpecialty(specialty);
        team.setWards(wards != null ? wards
            : new ArrayList<>());

        // Save team first
        Team saved = teamRepository.save(team);

        // Assign main consultant
        if (consultantIds != null
                && !consultantIds.isEmpty()) {
            Doctor consultant = doctorRepository
                .findById(consultantIds.get(0))
                .orElseThrow(() -> new RuntimeException(
                    "Consultant not found!"));
            // Check specialty
            if (!specialty.equals(
                    consultant.getSpecialty())) {
                throw new RuntimeException(
                    "Consultant specialty does not "
                    + "match team specialty!");
            }
            saved.setConsultant(consultant);
        }

        // Assign junior doctors via ManyToMany
        List<Doctor> juniors = new ArrayList<>();
        if (juniorDoctorIds != null) {
            for (Long doctorId : juniorDoctorIds) {
                Doctor doctor = doctorRepository
                    .findById(doctorId)
                    .orElseThrow(() ->
                        new RuntimeException(
                            "Doctor not found!"));
                // Check specialty
                if (!specialty.equals(
                        doctor.getSpecialty())) {
                    throw new RuntimeException(
                        "Doctor " + doctor.getFullName()
                        + " specialty does not match "
                        + "team specialty!");
                }
                juniors.add(doctor);
            }
        }
        saved.setDoctors(juniors);

        return teamRepository.save(saved);
    }

    // Add doctor to existing team
    @Transactional
    public void addDoctorToTeam(Long doctorId,
            Long teamId) {
        Team team = findById(teamId);
        Doctor doctor = doctorRepository
            .findById(doctorId)
            .orElseThrow(() -> new RuntimeException(
                "Doctor not found!"));

        // Check specialty
        if (team.getSpecialty() != null &&
            !team.getSpecialty().equals(
                doctor.getSpecialty())) {
            throw new RuntimeException(
                "Doctor specialty does not match "
                + "team specialty!");
        }

        if (doctor.getRole() == Doctor.Role.CONSULTANT) {
            team.setConsultant(doctor);
            teamRepository.save(team);
        } else {
            if (!team.getDoctors().contains(doctor)) {
                team.getDoctors().add(doctor);
                teamRepository.save(team);
            }
        }
    }

    // Remove doctor from team
    @Transactional
    public void removeDoctorFromTeam(Long doctorId,
            Long teamId) {
        Team team = findById(teamId);
        Doctor doctor = doctorRepository
            .findById(doctorId)
            .orElseThrow(() -> new RuntimeException(
                "Doctor not found!"));

        // If consultant remove from consultant field
        if (team.getConsultant() != null &&
            team.getConsultant().getId()
                .equals(doctorId)) {
            team.setConsultant(null);
        } else {
            // Remove from ManyToMany doctors list
            team.getDoctors().remove(doctor);
        }

        teamRepository.save(team);
    }

    // Update team
    @Transactional
    public Team updateTeam(Long teamId, String specialty,
            Long consultantId, List<Long> juniorDoctorIds,
            List<Ward> wards) {

        Team team = findById(teamId);
        team.setSpecialty(specialty);
        team.setWards(wards != null ? wards
            : new ArrayList<>());

        // Update consultant
        if (consultantId != null) {
            Doctor consultant = doctorRepository
                .findById(consultantId)
                .orElseThrow(() -> new RuntimeException(
                    "Consultant not found!"));
            if (!specialty.equals(
                    consultant.getSpecialty())) {
                throw new RuntimeException(
                    "Consultant specialty does not "
                    + "match team specialty!");
            }
            team.setConsultant(consultant);
        } else {
            team.setConsultant(null);
        }

        // Update junior doctors
        List<Doctor> juniors = new ArrayList<>();
        if (juniorDoctorIds != null
                && !juniorDoctorIds.isEmpty()) {
            for (Long doctorId : juniorDoctorIds) {
                Doctor doctor = doctorRepository
                    .findById(doctorId)
                    .orElseThrow(() ->
                        new RuntimeException(
                            "Doctor not found!"));
                if (!specialty.equals(
                        doctor.getSpecialty())) {
                    throw new RuntimeException(
                        "Doctor " + doctor.getFullName()
                        + " specialty does not match "
                        + "team specialty!");
                }
                juniors.add(doctor);
            }
        }
        team.setDoctors(juniors);

        return teamRepository.save(team);
    }

    // Delete team
    @Transactional
    public void deleteTeam(Long teamId) {
        Team team = findById(teamId);
        // Clear doctors list first
        team.getDoctors().clear();
        team.setConsultant(null);
        team.getWards().clear();
        teamRepository.save(team);
        teamRepository.deleteById(teamId);
    }

    // Convert teams to DTOs
    public List<TeamDTO> getAllTeamsAsDTO() {
        return teamRepository.findAll().stream()
            .map(team -> {
                TeamDTO dto = new TeamDTO();
                dto.setId(team.getId());
                dto.setTeamName(team.getTeamName());
                dto.setTeamCode(team.getTeamCode());
                dto.setSpecialty(team.getSpecialty());

                // Consultant info
                if (team.getConsultant() != null) {
                    dto.setConsultantName(
                        team.getConsultant().getFullName());
                    dto.setConsultantId(
                        team.getConsultant().getId());
                }

                // Junior doctors from ManyToMany
                List<TeamDTO.DoctorDTO> juniors =
                    team.getDoctors().stream()
                        .filter(d -> d.getRole() ==
                            Doctor.Role.JUNIOR)
                        .map(d -> {
                            TeamDTO.DoctorDTO ddto =
                                new TeamDTO.DoctorDTO();
                            ddto.setId(d.getId());
                            ddto.setFullName(d.getFullName());
                            ddto.setGrade(d.getGrade());
                            return ddto;
                        })
                        .collect(Collectors.toList());
                dto.setJuniorDoctors(juniors);

                // Wards
                if (team.getWards() != null) {
                    List<TeamDTO.WardDTO> wardDTOs =
                        team.getWards().stream()
                            .map(w -> {
                                TeamDTO.WardDTO wdto =
                                    new TeamDTO.WardDTO();
                                wdto.setId(w.getId());
                                wdto.setWardName(
                                    w.getWardName());
                                return wdto;
                            })
                            .collect(Collectors.toList());
                    dto.setWards(wardDTOs);
                }

                // Ward ids for edit form
                dto.setWardIds(team.getWards() != null
                    ? team.getWards().stream()
                        .map(Ward::getId)
                        .collect(Collectors.toList())
                    : new ArrayList<>());

                // Junior ids for edit form
                dto.setJuniorIds(team.getDoctors().stream()
                    .filter(d -> d.getRole() ==
                        Doctor.Role.JUNIOR)
                    .map(Doctor::getId)
                    .collect(Collectors.toList()));

                return dto;
            })
            .collect(Collectors.toList());
    }
}
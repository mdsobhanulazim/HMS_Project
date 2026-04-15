package com.hospital.management.repository;

import com.hospital.management.entity.Doctor;
import com.hospital.management.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    // SELECT * FROM doctors WHERE team_id = ?
    List<Doctor> findByTeam(Team team);

    // SELECT * FROM doctors WHERE team_id = ? AND role = 'CONSULTANT'
    List<Doctor> findByTeamAndRole(Team team, Doctor.Role role);

    // SELECT * FROM doctors WHERE user_id = ?
    Optional<Doctor> findByUserId(Long userId);

    // SELECT * FROM doctors WHERE email = ?
    boolean existsByEmail(String email);
}
package com.hospital.management.repository;

import com.hospital.management.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {

    // SELECT * FROM teams WHERE team_code = ?
    Optional<Team> findByTeamCode(String teamCode);

    // SELECT * FROM teams WHERE team_name = ?
    boolean existsByTeamName(String teamName);
}
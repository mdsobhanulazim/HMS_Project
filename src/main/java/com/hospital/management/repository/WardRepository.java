package com.hospital.management.repository;

import com.hospital.management.entity.Ward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface WardRepository extends JpaRepository<Ward, Long> {

    // SELECT * FROM wards WHERE gender = ?
    List<Ward> findByGender(Ward.Gender gender);

    // SELECT * FROM wards WHERE ward_name = ?
    boolean existsByWardName(String wardName);
}
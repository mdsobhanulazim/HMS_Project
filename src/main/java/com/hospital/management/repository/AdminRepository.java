package com.hospital.management.repository;

import com.hospital.management.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {

    // SELECT * FROM admins WHERE user_id = ?
    Optional<Admin> findByUserId(Long userId);
}
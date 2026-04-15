package com.hospital.management.repository;

import com.hospital.management.entity.Room;
import com.hospital.management.entity.Ward;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RoomRepository
        extends JpaRepository<Room, Long> {

    List<Room> findByWard(Ward ward);

    Optional<Room> findByWardAndRoomNumber(
        Ward ward, String roomNumber);

    boolean existsByWardAndRoomNumber(
        Ward ward, String roomNumber);
}
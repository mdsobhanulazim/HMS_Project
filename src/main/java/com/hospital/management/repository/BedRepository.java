package com.hospital.management.repository;

import com.hospital.management.entity.Bed;
import com.hospital.management.entity.Room;
import com.hospital.management.entity.Ward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface BedRepository
        extends JpaRepository<Bed, Long> {

    List<Bed> findByRoom(Room room);

    List<Bed> findByRoomAndOccupied(
        Room room, boolean occupied);

    // Find all available beds in a ward
    @Query("SELECT b FROM Bed b " +
           "WHERE b.room.ward = :ward " +
           "AND b.occupied = false")
    List<Bed> findAvailableBedsByWard(Ward ward);

    // Count occupied beds in a ward
    @Query("SELECT COUNT(b) FROM Bed b " +
           "WHERE b.room.ward = :ward " +
           "AND b.occupied = true")
    long countOccupiedBedsByWard(Ward ward);

    // Count total beds in a ward
    @Query("SELECT COUNT(b) FROM Bed b " +
           "WHERE b.room.ward = :ward")
    long countTotalBedsByWard(Ward ward);
}
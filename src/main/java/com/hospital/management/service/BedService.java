package com.hospital.management.service;

import com.hospital.management.entity.Bed;
import com.hospital.management.entity.Patient;
import com.hospital.management.entity.Room;
import com.hospital.management.entity.Ward;
import com.hospital.management.repository.BedRepository;
import com.hospital.management.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
public class BedService {

    @Autowired
    private BedRepository bedRepository;

    @Autowired
    private RoomRepository roomRepository;

    // Auto generate rooms and beds for a ward
    // Called when ward page loads for first time
    // 2 beds per room, rooms based on capacity
    @Transactional
    public void generateRoomsAndBeds(Ward ward) {

        // Check if rooms already generated
        List<Room> existingRooms =
            roomRepository.findByWard(ward);
        if (!existingRooms.isEmpty()) return;

        // Calculate number of rooms
        // capacity / 2 beds per room
        int totalRooms = (int) Math.ceil(
            ward.getCapacity() / 2.0);

        // Generate room number prefix from ward name
        // e.g. "Male Ward A" -> "MA"
        String prefix = generatePrefix(
            ward.getWardName());

        for (int i = 1; i <= totalRooms; i++) {
            Room room = new Room();
            room.setWard(ward);
            room.setRoomNumber(
                prefix + String.format("%02d", i));
            Room savedRoom = roomRepository.save(room);

            // Create 2 beds per room
            String[] bedNames = {"Bed A", "Bed B"};
            for (String bedName : bedNames) {
                Bed bed = new Bed();
                bed.setRoom(savedRoom);
                bed.setBedName(bedName);
                bed.setOccupied(false);
                bedRepository.save(bed);
            }
        }
    }

    // Assign bed to patient
    @Transactional
    public Bed assignBed(Patient patient, Ward ward) {
        List<Bed> availableBeds =
            bedRepository.findAvailableBedsByWard(ward);

        if (availableBeds.isEmpty()) {
            throw new RuntimeException(
                "No available beds in this ward!");
        }

        Bed bed = availableBeds.get(0);
        bed.setOccupied(true);
        bed.setPatient(patient);
        return bedRepository.save(bed);
    }

    // Release bed when patient discharged or transferred
    @Transactional
    public void releaseBed(Patient patient) {
        if (patient.getBed() != null) {
            Bed bed = patient.getBed();
            bed.setOccupied(false);
            bed.setPatient(null);
            bedRepository.save(bed);
        }
    }

    // Get all rooms for a ward
    public List<Room> getRoomsByWard(Ward ward) {
        return roomRepository.findByWard(ward);
    }

    // Get beds for a room
    public List<Bed> getBedsByRoom(Room room) {
        return bedRepository.findByRoom(room);
    }

    // Get total beds in a ward
    public long getTotalBeds(Ward ward) {
        return bedRepository.countTotalBedsByWard(ward);
    }

    // Get occupied beds in a ward
    public long getOccupiedBeds(Ward ward) {
        return bedRepository.countOccupiedBedsByWard(ward);
    }

    // Get available beds in a ward
    public long getAvailableBeds(Ward ward) {
        return getTotalBeds(ward) -
               getOccupiedBeds(ward);
    }

    // Find bed by id
    public Bed findById(Long id) {
        return bedRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                    "Bed not found with id: " + id));
    }

    // Generate room prefix from ward name
    private String generatePrefix(String wardName) {
        if (wardName == null || wardName.isBlank()) {
            return "R";
        }
        String[] words = wardName.split(" ");
        StringBuilder prefix = new StringBuilder();
        for (String word : words) {
            if (!word.isBlank()) {
                prefix.append(Character
                    .toUpperCase(word.charAt(0)));
            }
            if (prefix.length() >= 3) break;
        }
        return prefix.toString();
    }
}
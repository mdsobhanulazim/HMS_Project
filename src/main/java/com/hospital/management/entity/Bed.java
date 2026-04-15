package com.hospital.management.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "beds")
public class Bed {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 10)
    private String bedName;

    @Column(nullable = false)
    private boolean occupied = false;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    // Patient assigned to this bed
    // nullable - bed can be empty
    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id")
    private Patient patient;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getBedName() { return bedName; }
    public void setBedName(String b) { this.bedName = b; }
    public boolean isOccupied() { return occupied; }
    public void setOccupied(boolean o) { this.occupied = o; }
    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }
    public Patient getPatient() { return patient; }
    public void setPatient(Patient p) { this.patient = p; }
}
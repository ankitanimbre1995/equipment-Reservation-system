package com.example.equipment_reservation_system.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;

@Entity
@Table(name = "maintenance_windows")
@Data
public class MaintenanceWindow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private EquipmentInstance equipmentInstance;

    private Instant startTime;

    private Instant endTime;

    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    private User createdBy;

    private Instant createdAt;
}

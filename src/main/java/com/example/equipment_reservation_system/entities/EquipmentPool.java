package com.example.equipment_reservation_system.entities;

import com.example.equipment_reservation_system.enums.EquipmentPoolStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "equipment_pools")
@Data
public class EquipmentPool {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    @Enumerated(EnumType.STRING)
    private EquipmentPoolStatus status;

    private LocalDateTime createdAt;
}

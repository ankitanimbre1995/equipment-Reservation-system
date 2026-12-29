package com.example.equipment_reservation_system.entities;

import com.example.equipment_reservation_system.enums.EquipmentInstanceStatus;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "equipment_instances")
@Data
public class EquipmentInstance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pool_id", nullable = false)
    private EquipmentPool pool;

    @Enumerated(EnumType.STRING)
    private EquipmentInstanceStatus status;
}

package com.example.equipment_reservation_system.entities;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "reservation_allocations")
@Data
public class ReservationAllocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipment_instance_id", nullable = false)
    private EquipmentInstance equipmentInstance;
}

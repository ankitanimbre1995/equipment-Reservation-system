package com.example.equipment_reservation_system.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "reservation_allocations")
public class ReservationAllocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Reservation reservation;

    @ManyToOne(fetch = FetchType.LAZY)
    private EquipmentInstance equipmentInstance;
}

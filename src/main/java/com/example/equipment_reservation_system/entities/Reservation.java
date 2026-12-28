package com.example.equipment_reservation_system.entities;

import com.example.equipment_reservation_system.enums.ReservationStatus;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "reservations")
public class Reservation {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "user_id", nullable = false)
        private User user;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "equipment_instance_id", nullable = false)
        private EquipmentInstance equipmentInstance;

        @Column(nullable = false)
        private Instant startTime;

        @Column(nullable = false)
        private Instant endTime;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        private ReservationStatus status;

        @Column(nullable = false)
        private Instant createdAt;

}

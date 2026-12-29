package com.example.equipment_reservation_system.repositories;

import com.example.equipment_reservation_system.entities.ReservationAllocation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationAllocationRepository extends JpaRepository<ReservationAllocation, Long> {
}

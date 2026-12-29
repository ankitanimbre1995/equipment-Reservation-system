package com.example.equipment_reservation_system.repositories;

import com.example.equipment_reservation_system.entities.MaintenanceWindow;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaintenanceWindowRepository extends JpaRepository<MaintenanceWindow, Long> {
}

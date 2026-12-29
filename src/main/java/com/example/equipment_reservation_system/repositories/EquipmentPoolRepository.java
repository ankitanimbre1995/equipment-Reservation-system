package com.example.equipment_reservation_system.repositories;

import com.example.equipment_reservation_system.entities.EquipmentPool;
import com.example.equipment_reservation_system.enums.EquipmentPoolStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EquipmentPoolRepository  extends JpaRepository<EquipmentPool, Long> {
    List<EquipmentPool> findByStatus(EquipmentPoolStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM EquipmentPool p WHERE p.id = :id")
    Optional<EquipmentPool> findByIdForUpdate(@Param("id") Long id);
}

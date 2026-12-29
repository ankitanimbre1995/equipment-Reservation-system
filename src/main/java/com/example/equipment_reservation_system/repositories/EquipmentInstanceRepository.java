package com.example.equipment_reservation_system.repositories;

import com.example.equipment_reservation_system.entities.EquipmentInstance;
import com.example.equipment_reservation_system.entities.EquipmentPool;
import com.example.equipment_reservation_system.enums.EquipmentInstanceStatus;
import com.example.equipment_reservation_system.enums.EquipmentPoolStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface EquipmentInstanceRepository extends JpaRepository<EquipmentInstance, Long> {

    List<EquipmentInstance> findByPoolStatusAndStatus(
            EquipmentPoolStatus poolStatus,
            EquipmentInstanceStatus status
    );

    @Query("""
        SELECT ei
        FROM EquipmentInstance ei
        WHERE ei.pool.id = :poolId
          AND ei.status = :activeStatus

          AND NOT EXISTS (
              SELECT ra.id
              FROM ReservationAllocation ra
              JOIN ra.reservation r
              WHERE ra.equipmentInstance = ei
                AND r.status <> com.example.equipment_reservation_system.enums.ReservationStatus.CANCELLED
                AND r.startTime < :endTime
                AND r.endTime > :startTime
          )

          AND NOT EXISTS (
              SELECT mw.id
              FROM MaintenanceWindow mw
              WHERE mw.equipmentInstance = ei
                AND mw.startTime < :endTime
                AND mw.endTime > :startTime
          )
        """)
    List<EquipmentInstance> findAvailableInstances(
            @Param("poolId") Long poolId,
            @Param("activeStatus") EquipmentInstanceStatus activeStatus,
            @Param("startTime") Instant startTime,
            @Param("endTime") Instant endTime
    );
}

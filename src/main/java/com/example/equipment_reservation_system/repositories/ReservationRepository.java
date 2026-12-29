package com.example.equipment_reservation_system.repositories;

import com.example.equipment_reservation_system.entities.Reservation;
import com.example.equipment_reservation_system.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation,Long> {
    List<Reservation> findByUserId(Long userId);
    Optional<Reservation> findByIdAndUserId(Long id, Long userId);

    @Query("""
    SELECT DISTINCT r
    FROM ReservationAllocation ra
    JOIN ra.reservation r
    WHERE ra.equipmentInstance.id = :instanceId
      AND r.status = :confirmedStatus
      AND r.startTime < :maintenanceEnd
      AND r.endTime > :maintenanceStart
""")
    List<Reservation> findAffectedReservations(
            @Param("instanceId") Long instanceId,
            @Param("confirmedStatus") ReservationStatus confirmedStatus,
            @Param("maintenanceStart") Instant maintenanceStart,
            @Param("maintenanceEnd") Instant maintenanceEnd
    );

}

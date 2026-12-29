package com.example.equipment_reservation_system.dtos;

import com.example.equipment_reservation_system.enums.ReservationStatus;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;


public record ReservationResponseDto(
        Long id,
        Long poolId,
        String poolName,
        Integer quantity,
        Instant startTime,
        Instant endTime,
        ReservationStatus status,
        Instant createdAt
) {}

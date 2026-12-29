package com.example.equipment_reservation_system.dtos;

import com.example.equipment_reservation_system.enums.ReservationStatus;

import java.time.Instant;

public record NotificationResponseDto(
        Long id,
        Long reservationId,
        String poolName,
        Integer quantity,
        String equipmentInstanceName,
        Instant reservationStartTime,
        Instant reservationEndTime,
        String message,
        ReservationStatus status,
        boolean read,
        Instant createdAt
) {
}

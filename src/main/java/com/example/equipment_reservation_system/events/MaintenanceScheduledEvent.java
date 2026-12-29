package com.example.equipment_reservation_system.events;

import java.time.Instant;

public record MaintenanceScheduledEvent(
        Long maintenanceWindowId,
        Long equipmentInstanceId,
        Instant startTime,
        Instant endTime
) {
}
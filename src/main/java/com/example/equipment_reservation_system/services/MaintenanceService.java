package com.example.equipment_reservation_system.services;

import com.example.equipment_reservation_system.dtos.MaintenanceRequestDto;
import com.example.equipment_reservation_system.entities.EquipmentInstance;
import com.example.equipment_reservation_system.entities.MaintenanceWindow;
import com.example.equipment_reservation_system.entities.User;
import com.example.equipment_reservation_system.events.MaintenanceScheduledEvent;
import com.example.equipment_reservation_system.repositories.EquipmentInstanceRepository;
import com.example.equipment_reservation_system.repositories.MaintenanceWindowRepository;
import com.example.equipment_reservation_system.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class MaintenanceService {
    private final MaintenanceWindowRepository maintenanceRepository;
    private final EquipmentInstanceRepository equipmentInstanceRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void scheduleMaintenance(MaintenanceRequestDto request) {

        // 1. Validate time period
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End time must be after start time"
            );
        }

        // 2. Get logged-in manager
        String username = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User manager = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Manager not found"
                ));

        // 3. Find equipment instance
        EquipmentInstance instance =
                equipmentInstanceRepository.findById(
                        request.getEquipmentInstanceId()
                ).orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Equipment instance not found"
                ));

        // 4. Create maintenance window
        MaintenanceWindow maintenance = new MaintenanceWindow();

        maintenance.setEquipmentInstance(instance);
        maintenance.setStartTime(request.getStartTime());
        maintenance.setEndTime(request.getEndTime());
        maintenance.setDescription(request.getDescription());
        maintenance.setCreatedBy(manager);
        maintenance.setCreatedAt(Instant.now());

        maintenance = maintenanceRepository.save(maintenance);

        // 5. Publish event after saving maintenance
        eventPublisher.publishEvent(
                new MaintenanceScheduledEvent(
                        maintenance.getId(),
                        instance.getId(),
                        maintenance.getStartTime(),
                        maintenance.getEndTime()
                )
        );
    }
}

package com.example.equipment_reservation_system.controllers;

import com.example.equipment_reservation_system.dtos.MaintenanceRequestDto;
import com.example.equipment_reservation_system.services.MaintenanceService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Data
@AllArgsConstructor
@RestController
@RequestMapping("/api/manager")
public class MaintenanceController {
    private final MaintenanceService maintenanceService;

    @PostMapping("/maintenance")
    public ResponseEntity<String> scheduleMaintenance(
            @Valid @RequestBody MaintenanceRequestDto request) {

        maintenanceService.scheduleMaintenance(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Maintenance scheduled successfully");
    }
}

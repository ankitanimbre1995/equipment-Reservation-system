package com.example.equipment_reservation_system.controllers;

import com.example.equipment_reservation_system.dtos.EquipmentPoolResponseDto;
import com.example.equipment_reservation_system.services.EquipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/equipment")
@RequiredArgsConstructor
public class EquipmentController {

    public final EquipmentService equipmentService;
    @GetMapping
    public ResponseEntity<List<EquipmentPoolResponseDto>> getAvailablePools() {

        return ResponseEntity.ok(
                equipmentService.getAvailablePools()
        );
    }
}

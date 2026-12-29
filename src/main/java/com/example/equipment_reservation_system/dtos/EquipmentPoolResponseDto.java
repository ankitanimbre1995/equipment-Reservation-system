package com.example.equipment_reservation_system.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor


public class EquipmentPoolResponseDto {
    private Long id;
    private String name;
    private String description;

    private List<EquipmentInstanceResponseDto> availableInstances;
}


package com.example.equipment_reservation_system.dtos;

import com.example.equipment_reservation_system.enums.EquipmentInstanceStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EquipmentInstanceResponseDto {
    private Long id;
    private String name;
    private EquipmentInstanceStatus status;
}

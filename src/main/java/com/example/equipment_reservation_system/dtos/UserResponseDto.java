package com.example.equipment_reservation_system.dtos;

import com.example.equipment_reservation_system.enums.Role;
import lombok.Data;

@Data
public class UserResponseDto {
    private Long id;
    private String username;
    private String mailId;
    private Role role;
}

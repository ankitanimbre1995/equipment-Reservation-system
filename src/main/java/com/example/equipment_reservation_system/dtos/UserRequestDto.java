package com.example.equipment_reservation_system.dtos;

import lombok.Data;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
public class UserRequestDto {


    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    public String mailId;

    @NotBlank(message = "Password is required")
    public String password;

    @NotBlank(message = "Role is required")
    @Size(max = 20, message = "Role cannot exceed 20 characters")
    public String role;
}


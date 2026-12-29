package com.example.equipment_reservation_system.controllers;

import com.example.equipment_reservation_system.dtos.UserRequestDto;
import com.example.equipment_reservation_system.dtos.UserResponseDto;
import com.example.equipment_reservation_system.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    public final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<UserResponseDto> authenticateUser(@Valid @RequestBody UserRequestDto userDto){
        UserResponseDto response = userService.authenticateUser(userDto);

        return ResponseEntity
                .status(HttpStatus.OK).body(response);

    }
}

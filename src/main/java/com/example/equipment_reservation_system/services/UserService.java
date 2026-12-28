package com.example.equipment_reservation_system.services;

import com.example.equipment_reservation_system.dtos.UserRequestDto;
import com.example.equipment_reservation_system.dtos.UserResponseDto;
import com.example.equipment_reservation_system.entities.User;
import com.example.equipment_reservation_system.exception.UserNotFoundException;
import com.example.equipment_reservation_system.repositories.UserRepository;
import com.example.equipment_reservation_system.utils.EntityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    public final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponseDto authenticateUser(UserRequestDto userDto) {

        User user = userRepository
                .findByMailId(userDto.getMailId())
                .orElseThrow(() ->
                        new UserNotFoundException("Invalid email or password")
                );

        if (!passwordEncoder.matches(
                userDto.getPassword(),
                user.getPassword())) {

            throw new UserNotFoundException(
                    "Invalid email or password"
            );
        }

        return EntityUtil.toDto(user, UserResponseDto.class);
    }
}

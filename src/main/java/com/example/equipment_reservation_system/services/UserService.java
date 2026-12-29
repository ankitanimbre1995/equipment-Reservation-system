package com.example.equipment_reservation_system.services;

import com.example.equipment_reservation_system.dtos.UserRequestDto;
import com.example.equipment_reservation_system.dtos.UserResponseDto;
import com.example.equipment_reservation_system.entities.User;
import com.example.equipment_reservation_system.exception.UserNotFoundException;
import com.example.equipment_reservation_system.repositories.UserRepository;
import com.example.equipment_reservation_system.utils.EntityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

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
    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found: " + username
                        )
                );

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .disabled(!user.isEnabled())
                .build();
    }
}

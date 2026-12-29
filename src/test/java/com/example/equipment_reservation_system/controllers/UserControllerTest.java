package com.example.equipment_reservation_system.controllers;

import com.example.equipment_reservation_system.configurations.SecurityConfig;
import com.example.equipment_reservation_system.dtos.UserRequestDto;
import com.example.equipment_reservation_system.dtos.UserResponseDto;
import com.example.equipment_reservation_system.enums.Role;
import com.example.equipment_reservation_system.services.UserService;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private UserService userService;

    private UserRequestDto createValidRequest() {

        UserRequestDto request = new UserRequestDto();

        request.setMailId("user@example.com");
        request.setPassword("user123");
        request.setRole("USER");

        return request;
    }

    private UserResponseDto createResponse() {

        UserResponseDto response = new UserResponseDto();

        response.setId(1L);
        response.setUsername("user1");
        response.setMailId("user@example.com");
        response.setRole(Role.USER);

        return response;
    }

    @Test
    void shouldAuthenticateUserSuccessfully() throws Exception {

        UserRequestDto request = createValidRequest();

        when(userService.authenticateUser(
                any(UserRequestDto.class)
        )).thenReturn(createResponse());

        mockMvc.perform(post("/api/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("user1"))
                .andExpect(jsonPath("$.mailId")
                        .value("user@example.com"))
                .andExpect(jsonPath("$.role").value("USER"));

        verify(userService).authenticateUser(
                any(UserRequestDto.class)
        );
    }

    @Test
    void shouldRejectInvalidEmail() throws Exception {

        UserRequestDto request = createValidRequest();
        request.setMailId("invalid-email");

        mockMvc.perform(post("/api/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void shouldRejectMissingEmail() throws Exception {

        UserRequestDto request = createValidRequest();
        request.setMailId("");

        mockMvc.perform(post("/api/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void shouldRejectMissingPassword() throws Exception {

        UserRequestDto request = createValidRequest();
        request.setPassword("");

        mockMvc.perform(post("/api/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void shouldRejectMissingRole() throws Exception {

        UserRequestDto request = createValidRequest();
        request.setRole("");

        mockMvc.perform(post("/api/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void shouldReturnUnauthorizedForIncorrectCredentials()
            throws Exception {

        UserRequestDto request = createValidRequest();

        when(userService.authenticateUser(
                any(UserRequestDto.class)
        )).thenThrow(new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid credentials"
        ));

        mockMvc.perform(post("/api/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());

        verify(userService).authenticateUser(
                any(UserRequestDto.class)
        );
    }
}


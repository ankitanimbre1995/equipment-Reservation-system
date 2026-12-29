package com.example.equipment_reservation_system.controllers;

import com.example.equipment_reservation_system.configurations.SecurityConfig;
import com.example.equipment_reservation_system.dtos.MaintenanceRequestDto;
import com.example.equipment_reservation_system.services.MaintenanceService;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MaintenanceController.class)
@Import(SecurityConfig.class)
class MaintenanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private MaintenanceService maintenanceService;

    @Test
    @WithMockUser(username = "manager", roles = "MANAGER")
    void shouldScheduleMaintenanceSuccessfully() throws Exception {

        MaintenanceRequestDto request = new MaintenanceRequestDto();
        request.setEquipmentInstanceId(10L);
        request.setStartTime(
                Instant.parse("2027-01-05T09:00:00Z")
        );
        request.setEndTime(
                Instant.parse("2027-01-05T12:00:00Z")
        );
        request.setDescription("Routine maintenance");

        mockMvc.perform(post("/api/manager/maintenance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().string(
                        "Maintenance scheduled successfully"
                ));

        verify(maintenanceService).scheduleMaintenance(any(
                MaintenanceRequestDto.class
        ));
    }

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void shouldRejectNormalUser() throws Exception {

        MaintenanceRequestDto request = new MaintenanceRequestDto();
        request.setEquipmentInstanceId(10L);
        request.setStartTime(
                Instant.parse("2027-01-05T09:00:00Z")
        );
        request.setEndTime(
                Instant.parse("2027-01-05T12:00:00Z")
        );

        mockMvc.perform(post("/api/manager/maintenance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(maintenanceService);
    }

    @Test
    void shouldRejectUnauthenticatedRequest() throws Exception {

        MaintenanceRequestDto request = new MaintenanceRequestDto();
        request.setEquipmentInstanceId(10L);
        request.setStartTime(
                Instant.parse("2027-01-05T09:00:00Z")
        );
        request.setEndTime(
                Instant.parse("2027-01-05T12:00:00Z")
        );

        mockMvc.perform(post("/api/manager/maintenance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(maintenanceService);
    }

    @Test
    @WithMockUser(username = "manager", roles = "MANAGER")
    void shouldRejectInvalidRequestBody() throws Exception {

        MaintenanceRequestDto request = new MaintenanceRequestDto();
        request.setEquipmentInstanceId(10L);
        request.setStartTime(null);
        request.setEndTime(
                Instant.parse("2027-01-05T12:00:00Z")
        );

        mockMvc.perform(post("/api/manager/maintenance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(maintenanceService);
    }
}


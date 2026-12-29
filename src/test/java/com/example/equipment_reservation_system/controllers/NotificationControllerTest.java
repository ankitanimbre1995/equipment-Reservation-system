package com.example.equipment_reservation_system.controllers;

import com.example.equipment_reservation_system.configurations.SecurityConfig;
import com.example.equipment_reservation_system.dtos.NotificationResponseDto;
import com.example.equipment_reservation_system.enums.ReservationStatus;
import com.example.equipment_reservation_system.services.NotificationService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
@Import(SecurityConfig.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private NotificationService notificationService;

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void shouldReturnMyNotifications() throws Exception {

        NotificationResponseDto notification =
                new NotificationResponseDto(
                        1L,
                        100L,
                        "Hammers",
                        1,
                        "hammer1",
                        Instant.parse("2027-01-05T09:00:00Z"),
                        Instant.parse("2027-01-05T12:00:00Z"),
                        "Your reservation may be affected by maintenance.",
                        ReservationStatus.AT_RISK,
                        false,
                        Instant.parse("2026-12-29T10:00:00Z")
                );

        when(notificationService.getMyNotifications())
                .thenReturn(List.of(notification));

        mockMvc.perform(get("/api/notification")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].reservationId").value(100))
                .andExpect(jsonPath("$[0].poolName").value("Hammers"))
                .andExpect(jsonPath("$[0].equipmentInstanceName").value("hammer1"))
                .andExpect(jsonPath("$[0].status").value("AT_RISK"))
                .andExpect(jsonPath("$[0].read").value(false));

        verify(notificationService).getMyNotifications();
    }

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void shouldReturnEmptyNotificationList() throws Exception {

        when(notificationService.getMyNotifications())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/notification"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(notificationService).getMyNotifications();
    }

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void shouldMarkNotificationAsRead() throws Exception {

        mockMvc.perform(patch("/api/notification/1/read")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(notificationService).markAsRead(1L);
    }

    @Test
    void shouldRejectUnauthenticatedGetRequest() throws Exception {

        mockMvc.perform(get("/api/notification"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(notificationService);
    }

    @Test
    void shouldRejectUnauthenticatedPatchRequest() throws Exception {

        mockMvc.perform(patch("/api/notification/1/read")
                        .with(csrf()))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(notificationService);
    }


}


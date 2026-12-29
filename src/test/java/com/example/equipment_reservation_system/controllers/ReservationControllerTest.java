package com.example.equipment_reservation_system.controllers;

import com.example.equipment_reservation_system.configurations.SecurityConfig;
import com.example.equipment_reservation_system.dtos.ReservationRequestDto;
import com.example.equipment_reservation_system.dtos.ReservationResponseDto;
import com.example.equipment_reservation_system.enums.ReservationStatus;
import com.example.equipment_reservation_system.services.ReservationService;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReservationController.class)
@Import(SecurityConfig.class)
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @org.springframework.test.context.bean.override.mockito.MockitoBean
    private ReservationService reservationService;

    private ReservationRequestDto createValidRequest() {

        ReservationRequestDto request = new ReservationRequestDto();

        request.setPoolId(1L);
        request.setQuantity(2);
        request.setStartTime(
                Instant.parse("2027-01-05T09:00:00Z")
        );
        request.setEndTime(
                Instant.parse("2027-01-05T12:00:00Z")
        );

        return request;
    }

    private ReservationResponseDto createResponse() {

        return new ReservationResponseDto(
                100L,
                1L,
                "Hammers",
                2,
                Instant.parse("2027-01-05T09:00:00Z"),
                Instant.parse("2027-01-05T12:00:00Z"),
                ReservationStatus.CONFIRMED,
                Instant.parse("2026-12-29T10:00:00Z")
        );
    }

    // 1. Create reservation successfully

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void shouldCreateReservationSuccessfully() throws Exception {

        ReservationRequestDto request = createValidRequest();

        when(reservationService.createReservation(
                any(ReservationRequestDto.class)
        )).thenReturn(createResponse());

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.poolId").value(1))
                .andExpect(jsonPath("$.poolName").value("Hammers"))
                .andExpect(jsonPath("$.quantity").value(2))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        verify(reservationService).createReservation(
                any(ReservationRequestDto.class)
        );
    }

    // 2. Reject invalid reservation request

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void shouldRejectInvalidReservationRequest() throws Exception {

        ReservationRequestDto request = createValidRequest();

        request.setQuantity(0);

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(reservationService);
    }

    // 3. Get user's reservations

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void shouldReturnMyReservations() throws Exception {

        when(reservationService.getMyReservations())
                .thenReturn(List.of(createResponse()));

        mockMvc.perform(get("/api/reservations")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(100))
                .andExpect(jsonPath("$[0].poolName").value("Hammers"))
                .andExpect(jsonPath("$[0].status").value("CONFIRMED"));

        verify(reservationService).getMyReservations();
    }

    // 4. Return empty reservation list

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void shouldReturnEmptyReservationList() throws Exception {

        when(reservationService.getMyReservations())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/reservations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // 5. Cancel reservation successfully

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void shouldCancelReservationSuccessfully() throws Exception {

        mockMvc.perform(patch("/api/reservations/100/cancel"))
                .andExpect(status().isNoContent());

        verify(reservationService).cancelReservation(100L);
    }

    // 6. Reject unauthenticated reservation creation

    @Test
    void shouldRejectUnauthenticatedReservationCreation()
            throws Exception {

        ReservationRequestDto request = createValidRequest();

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(reservationService);
    }

    // 7. Reject unauthenticated reservation retrieval

    @Test
    void shouldRejectUnauthenticatedReservationRetrieval()
            throws Exception {

        mockMvc.perform(get("/api/reservations"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(reservationService);
    }

    // 8. Reject unauthenticated cancellation

    @Test
    void shouldRejectUnauthenticatedCancellation()
            throws Exception {

        mockMvc.perform(patch("/api/reservations/100/cancel"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(reservationService);
    }
}


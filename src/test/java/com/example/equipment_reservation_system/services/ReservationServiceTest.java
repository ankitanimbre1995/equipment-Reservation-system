package com.example.equipment_reservation_system.services;

import com.example.equipment_reservation_system.dtos.ReservationRequestDto;
import com.example.equipment_reservation_system.dtos.ReservationResponseDto;
import com.example.equipment_reservation_system.entities.EquipmentInstance;
import com.example.equipment_reservation_system.entities.EquipmentPool;
import com.example.equipment_reservation_system.entities.Reservation;
import com.example.equipment_reservation_system.entities.User;
import com.example.equipment_reservation_system.enums.EquipmentInstanceStatus;
import com.example.equipment_reservation_system.enums.EquipmentPoolStatus;
import com.example.equipment_reservation_system.enums.ReservationStatus;
import com.example.equipment_reservation_system.repositories.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private ReservationAllocationRepository allocationRepository;

    @Mock
    private EquipmentPoolRepository equipmentPoolRepository;

    @Mock
    private EquipmentInstanceRepository equipmentInstanceRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ReservationService reservationService;

    private User user;
    private EquipmentPool pool;
    private EquipmentInstance instance;

    @BeforeEach
    void setUp() {

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "user1", "password", List.of()
                )
        );

        user = new User();
        user.setId(1L);
        user.setUsername("user1");

        pool = new EquipmentPool();
        pool.setId(1L);
        pool.setName("Hammers");
        pool.setStatus(EquipmentPoolStatus.ACTIVE);

        instance = new EquipmentInstance();
        instance.setId(1L);
        instance.setName("hammer1");
        instance.setPool(pool);
        instance.setStatus(EquipmentInstanceStatus.ACTIVE);
    }

    @Test
    void shouldCreateReservationWhenEquipmentIsAvailable() {

        // Arrange
        ReservationRequestDto request = new ReservationRequestDto();
        request.setPoolId(1L);
        request.setQuantity(1);
        request.setStartTime(Instant.parse("2027-01-05T09:00:00Z"));
        request.setEndTime(Instant.parse("2027-01-05T12:00:00Z"));

        when(userRepository.findByUsername("user1"))
                .thenReturn(Optional.of(user));

        when(equipmentPoolRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(pool));

        when(equipmentInstanceRepository.findAvailableInstances(
                eq(1L),
                eq(EquipmentInstanceStatus.ACTIVE),
                any(Instant.class),
                any(Instant.class)
        )).thenReturn(List.of(instance));

        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(invocation -> {
                    Reservation reservation = invocation.getArgument(0);
                    reservation.setId(101L);
                    return reservation;
                });

        // Act
        ReservationResponseDto response =
                reservationService.createReservation(request);

        // Assert
        assertEquals(101L, response.id());
        assertEquals(1L, response.poolId());
        assertEquals("Hammers", response.poolName());
        assertEquals(1, response.quantity());
        assertEquals(ReservationStatus.CONFIRMED, response.status());

        verify(reservationRepository, times(1))
                .save(any(Reservation.class));

        verify(allocationRepository, times(1))
                .saveAll(anyList());
    }

    @Test
    void shouldRejectReservationWhenEquipmentIsUnavailable() {

        // Arrange
        ReservationRequestDto request = new ReservationRequestDto();
        request.setPoolId(1L);
        request.setQuantity(2);
        request.setStartTime(Instant.parse("2027-01-05T09:00:00Z"));
        request.setEndTime(Instant.parse("2027-01-05T12:00:00Z"));

        when(userRepository.findByUsername("user1"))
                .thenReturn(Optional.of(user));

        when(equipmentPoolRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(pool));

        // Only one instance available, but user requests two
        when(equipmentInstanceRepository.findAvailableInstances(
                eq(1L),
                eq(EquipmentInstanceStatus.ACTIVE),
                any(Instant.class),
                any(Instant.class)
        )).thenReturn(List.of(instance));

        // Act and Assert
        assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> reservationService.createReservation(request)
        );

        // Reservation must not be saved
        verify(reservationRepository, never())
                .save(any(Reservation.class));

        verify(allocationRepository, never())
                .saveAll(anyList());
    }

    @Test
    void shouldRejectReservationWhenEndTimeIsBeforeStartTime() {

        ReservationRequestDto request = new ReservationRequestDto();
        request.setPoolId(1L);
        request.setQuantity(1);
        request.setStartTime(Instant.parse("2027-01-05T12:00:00Z"));
        request.setEndTime(Instant.parse("2027-01-05T09:00:00Z"));

        assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> reservationService.createReservation(request)
        );

        verifyNoInteractions(userRepository);
        verifyNoInteractions(reservationRepository);
    }

    @Test
    void shouldCancelOwnReservation() {

        // Arrange
        Reservation reservation = new Reservation();
        reservation.setId(101L);
        reservation.setUser(user);
        reservation.setStatus(ReservationStatus.CONFIRMED);

        when(userRepository.findByUsername("user1"))
                .thenReturn(Optional.of(user));

        when(reservationRepository.findByIdAndUserId(101L, 1L))
                .thenReturn(Optional.of(reservation));

        // Act
        reservationService.cancelReservation(101L);

        // Assert
        assertEquals(
                ReservationStatus.CANCELLED,
                reservation.getStatus()
        );

        verify(reservationRepository).save(reservation);
    }

    @Test
    void shouldNotAllowUserToCancelAnotherUsersReservation() {

        when(userRepository.findByUsername("user1"))
                .thenReturn(Optional.of(user));

        // Reservation 101 does not belong to user1
        when(reservationRepository.findByIdAndUserId(101L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                org.springframework.web.server.ResponseStatusException.class,
                () -> reservationService.cancelReservation(101L)
        );

        verify(reservationRepository, never()).save(any());
    }

    @org.junit.jupiter.api.AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }
}

package com.example.equipment_reservation_system.services;

import com.example.equipment_reservation_system.dtos.NotificationResponseDto;
import com.example.equipment_reservation_system.entities.*;
import com.example.equipment_reservation_system.enums.ReservationStatus;
import com.example.equipment_reservation_system.repositories.NotificationRepository;
import com.example.equipment_reservation_system.repositories.ReservationAllocationRepository;
import com.example.equipment_reservation_system.repositories.UserRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ReservationAllocationRepository allocationRepository;

    @InjectMocks
    private NotificationService notificationService;

    private User user;
    private Reservation reservation;
    private Notification notification;
    private ReservationAllocation allocation;
    private EquipmentInstance instance;

    @BeforeEach
    void setUp() {

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "user1",
                        "password"
                )
        );

        user = new User();
        user.setId(1L);
        user.setUsername("user1");

        EquipmentPool pool = new EquipmentPool();
        pool.setId(5L);
        pool.setName("Hammers");

        reservation = new Reservation();
        reservation.setId(100L);
        reservation.setUser(user);
        reservation.setEquipmentPool(pool);
        reservation.setQuantity(1);
        reservation.setStartTime(
                Instant.parse("2027-01-05T09:00:00Z")
        );
        reservation.setEndTime(
                Instant.parse("2027-01-05T12:00:00Z")
        );
        reservation.setStatus(ReservationStatus.AT_RISK);

        instance = new EquipmentInstance();
        instance.setId(10L);
        instance.setName("hammer1");

        allocation = new ReservationAllocation();
        allocation.setId(20L);
        allocation.setReservation(reservation);
        allocation.setEquipmentInstance(instance);

        notification = new Notification();
        notification.setId(50L);
        notification.setUser(user);
        notification.setReservation(reservation);
        notification.setMessage(
                "Your reservation may be affected by maintenance."
        );
        notification.setRead(false);
        notification.setCreatedAt(
                Instant.parse("2026-12-29T10:00:00Z")
        );
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldReturnOnlyLoggedInUsersNotifications() {

        when(userRepository.findByUsername("user1"))
                .thenReturn(Optional.of(user));

        when(notificationRepository
                .findByUserIdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(notification));

        when(allocationRepository.findByReservationId(100L))
                .thenReturn(List.of(allocation));

        List<NotificationResponseDto> result =
                notificationService.getMyNotifications();

        assertEquals(1, result.size());

        NotificationResponseDto dto = result.get(0);

        assertEquals(50L, dto.id());
        assertEquals(100L, dto.reservationId());
        assertEquals("Hammers", dto.poolName());
        assertEquals(1, dto.quantity());
        assertEquals("hammer1", dto.equipmentInstanceName());
        assertEquals(ReservationStatus.AT_RISK, dto.status());
        assertFalse(dto.read());

        verify(notificationRepository)
                .findByUserIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void shouldReturnEmptyListWhenUserHasNoNotifications() {

        when(userRepository.findByUsername("user1"))
                .thenReturn(Optional.of(user));

        when(notificationRepository
                .findByUserIdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of());

        List<NotificationResponseDto> result =
                notificationService.getMyNotifications();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verifyNoInteractions(allocationRepository);
    }

    @Test
    void shouldMarkOwnNotificationAsRead() {

        when(userRepository.findByUsername("user1"))
                .thenReturn(Optional.of(user));

        when(notificationRepository.findByIdAndUserId(50L, 1L))
                .thenReturn(Optional.of(notification));

        notificationService.markAsRead(50L);

        assertTrue(notification.isRead());

        verify(notificationRepository).save(notification);
    }

    @Test
    void shouldNotMarkAnotherUsersNotificationAsRead() {

        when(userRepository.findByUsername("user1"))
                .thenReturn(Optional.of(user));

        // Repository does not return notifications owned by other users
        when(notificationRepository.findByIdAndUserId(50L, 1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> notificationService.markAsRead(50L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(notificationRepository, never())
                .save(any(Notification.class));
    }

    @Test
    void shouldFailWhenLoggedInUserDoesNotExist() {

        when(userRepository.findByUsername("user1"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> notificationService.getMyNotifications()
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verifyNoInteractions(notificationRepository);
    }

    @Test
    void shouldFailWhenNotificationDoesNotExist() {

        when(userRepository.findByUsername("user1"))
                .thenReturn(Optional.of(user));

        when(notificationRepository.findByIdAndUserId(999L, 1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> notificationService.markAsRead(999L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(notificationRepository, never())
                .save(any(Notification.class));
    }
}


package com.example.equipment_reservation_system.services;

import com.example.equipment_reservation_system.entities.*;
import com.example.equipment_reservation_system.enums.ReservationStatus;
import com.example.equipment_reservation_system.events.ImpactAssessmentService;
import com.example.equipment_reservation_system.events.MaintenanceScheduledEvent;
import com.example.equipment_reservation_system.repositories.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ImpactAssessmentServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private ImpactAssessmentService impactAssessmentService;

    @Test
    void shouldMarkReservationAtRiskAndCreateNotification() {

        // Arrange
        User user = new User();
        user.setId(1L);
        user.setUsername("user1");

        Reservation reservation = new Reservation();
        reservation.setId(101L);
        reservation.setUser(user);
        reservation.setStatus(ReservationStatus.CONFIRMED);

        MaintenanceScheduledEvent event =
                new MaintenanceScheduledEvent(
                        1L,
                        11L,
                        Instant.parse("2027-01-05T10:00:00Z"),
                        Instant.parse("2027-01-05T11:00:00Z")
                );

        when(reservationRepository.findAffectedReservations(
                eq(11L),
                eq(ReservationStatus.CONFIRMED),
                any(Instant.class),
                any(Instant.class)
        )).thenReturn(List.of(reservation));

        // Act
        impactAssessmentService.processMaintenanceImpact(event);

        // Assert: reservation status changed
        assertEquals(
                ReservationStatus.AT_RISK,
                reservation.getStatus()
        );

        // Assert: notification saved
        ArgumentCaptor<Iterable<Notification>> captor =
                ArgumentCaptor.forClass(Iterable.class);

        verify(notificationRepository).saveAll(captor.capture());

        List<Notification> savedNotifications = new ArrayList<>();
        captor.getValue().forEach(savedNotifications::add);

        assertEquals(1, savedNotifications.size());

        Notification notification = savedNotifications.get(0);

        assertEquals(1L, notification.getUser().getId());
        assertEquals(101L, notification.getReservation().getId());
        assertFalse(notification.isRead());
    }

    @Test
    void shouldNotCreateNotificationWhenNoReservationIsAffected() {

        // Arrange
        MaintenanceScheduledEvent event =
                new MaintenanceScheduledEvent(
                        1L,
                        11L,
                        Instant.parse("2027-01-05T10:00:00Z"),
                        Instant.parse("2027-01-05T11:00:00Z")
                );

        when(reservationRepository.findAffectedReservations(
                anyLong(),
                any(ReservationStatus.class),
                any(Instant.class),
                any(Instant.class)
        )).thenReturn(List.of());

        // Act
        impactAssessmentService.processMaintenanceImpact(event);

        // Assert
        verify(notificationRepository).saveAll(anyList());    }
}

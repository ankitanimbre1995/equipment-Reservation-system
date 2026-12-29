package com.example.equipment_reservation_system.events;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MaintenanceEventListenerTest {

    @Mock
    private ImpactAssessmentService impactAssessmentService;

    @InjectMocks
    private MaintenanceEventListener maintenanceEventListener;

    @Test
    void shouldProcessMaintenanceScheduledEvent() {

        // Arrange: create a maintenance event
        MaintenanceScheduledEvent event =
                new MaintenanceScheduledEvent(
                        100L,
                        10L,
                        Instant.parse("2027-01-05T09:00:00Z"),
                        Instant.parse("2027-01-05T12:00:00Z")
                );

        // Act: invoke the listener
        maintenanceEventListener.handleMaintenanceScheduled(event);

        // Assert: verify the event was passed to the service
        verify(impactAssessmentService, times(1))
                .processMaintenanceImpact(event);
    }

    @Test
    void shouldNotProcessEventMoreThanOncePerInvocation() {

        MaintenanceScheduledEvent event =
                new MaintenanceScheduledEvent(
                        101L,
                        11L,
                        Instant.parse("2027-01-06T09:00:00Z"),
                        Instant.parse("2027-01-06T12:00:00Z")
                );

        maintenanceEventListener.handleMaintenanceScheduled(event);

        verify(impactAssessmentService, times(1))
                .processMaintenanceImpact(event);

        verifyNoMoreInteractions(impactAssessmentService);
    }

    @Test
    void shouldPassCorrectEventDetailsToImpactAssessmentService() {

        MaintenanceScheduledEvent event =
                new MaintenanceScheduledEvent(
                        200L,
                        20L,
                        Instant.parse("2027-01-07T09:00:00Z"),
                        Instant.parse("2027-01-07T12:00:00Z")
                );

        maintenanceEventListener.handleMaintenanceScheduled(event);

        verify(impactAssessmentService).processMaintenanceImpact(
                argThat(receivedEvent ->
                        receivedEvent.maintenanceWindowId().equals(200L)
                                && receivedEvent.equipmentInstanceId().equals(20L)
                                && receivedEvent.startTime().equals(
                                Instant.parse("2027-01-07T09:00:00Z")
                        )
                                && receivedEvent.endTime().equals(
                                Instant.parse("2027-01-07T12:00:00Z")
                        )
                )
        );
    }
}


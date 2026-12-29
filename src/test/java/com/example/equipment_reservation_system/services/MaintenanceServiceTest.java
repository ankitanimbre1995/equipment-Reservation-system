package com.example.equipment_reservation_system.services;

import com.example.equipment_reservation_system.dtos.MaintenanceRequestDto;
import com.example.equipment_reservation_system.entities.EquipmentInstance;
import com.example.equipment_reservation_system.entities.MaintenanceWindow;
import com.example.equipment_reservation_system.entities.User;
import com.example.equipment_reservation_system.events.MaintenanceScheduledEvent;
import com.example.equipment_reservation_system.repositories.EquipmentInstanceRepository;
import com.example.equipment_reservation_system.repositories.MaintenanceWindowRepository;
import com.example.equipment_reservation_system.repositories.UserRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MaintenanceServiceTest {

    @Mock
    private MaintenanceWindowRepository maintenanceRepository;

    @Mock
    private EquipmentInstanceRepository equipmentInstanceRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private MaintenanceService maintenanceService;

    private User manager;
    private EquipmentInstance instance;
    private MaintenanceRequestDto request;

    private final Instant startTime =
            Instant.parse("2027-01-05T09:00:00Z");

    private final Instant endTime =
            Instant.parse("2027-01-05T12:00:00Z");

    @BeforeEach
    void setUp() {
        // Simulate a logged-in manager
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "manager",
                        "password"
                )
        );

        manager = new User();
        manager.setId(1L);
        manager.setUsername("manager");

        instance = new EquipmentInstance();
        instance.setId(10L);

        request = new MaintenanceRequestDto();
        request.setEquipmentInstanceId(10L);
        request.setStartTime(startTime);
        request.setEndTime(endTime);
        request.setDescription("Routine maintenance");
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldScheduleMaintenanceAndPublishEvent() {

        when(userRepository.findByUsername("manager"))
                .thenReturn(Optional.of(manager));

        when(equipmentInstanceRepository.findById(10L))
                .thenReturn(Optional.of(instance));

        // Simulate the database assigning an ID
        when(maintenanceRepository.save(any(MaintenanceWindow.class)))
                .thenAnswer(invocation -> {
                    MaintenanceWindow saved = invocation.getArgument(0);
                    saved.setId(100L);
                    return saved;
                });

        maintenanceService.scheduleMaintenance(request);

        // Verify maintenance was saved
        ArgumentCaptor<MaintenanceWindow> captor =
                ArgumentCaptor.forClass(MaintenanceWindow.class);

        verify(maintenanceRepository).save(captor.capture());

        MaintenanceWindow saved = captor.getValue();

        assertEquals(instance, saved.getEquipmentInstance());
        assertEquals(manager, saved.getCreatedBy());
        assertEquals(startTime, saved.getStartTime());
        assertEquals(endTime, saved.getEndTime());
        assertEquals("Routine maintenance", saved.getDescription());
        assertNotNull(saved.getCreatedAt());

        // Verify the event was published
        ArgumentCaptor<MaintenanceScheduledEvent> eventCaptor =
                ArgumentCaptor.forClass(MaintenanceScheduledEvent.class);

        verify(eventPublisher).publishEvent(eventCaptor.capture());

        MaintenanceScheduledEvent event = eventCaptor.getValue();

        assertEquals(100L, event.maintenanceWindowId());
        assertEquals(10L, event.equipmentInstanceId());
        assertEquals(startTime, event.startTime());
        assertEquals(endTime, event.endTime());
    }

    @Test
    void shouldRejectMaintenanceWhenEndTimeIsBeforeStartTime() {

        request.setStartTime(endTime);
        request.setEndTime(startTime);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> maintenanceService.scheduleMaintenance(request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verifyNoInteractions(
                userRepository,
                equipmentInstanceRepository,
                maintenanceRepository,
                eventPublisher
        );
    }

    @Test
    void shouldRejectMaintenanceWhenEndTimeEqualsStartTime() {

        request.setEndTime(startTime);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> maintenanceService.scheduleMaintenance(request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verifyNoInteractions(
                userRepository,
                equipmentInstanceRepository,
                maintenanceRepository,
                eventPublisher
        );
    }

    @Test
    void shouldFailWhenManagerDoesNotExist() {

        when(userRepository.findByUsername("manager"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> maintenanceService.scheduleMaintenance(request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verifyNoInteractions(
                equipmentInstanceRepository,
                maintenanceRepository,
                eventPublisher
        );
    }

    @Test
    void shouldFailWhenEquipmentInstanceDoesNotExist() {

        when(userRepository.findByUsername("manager"))
                .thenReturn(Optional.of(manager));

        when(equipmentInstanceRepository.findById(10L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> maintenanceService.scheduleMaintenance(request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(maintenanceRepository, never())
                .save(any(MaintenanceWindow.class));

        verifyNoInteractions(eventPublisher);
    }
}


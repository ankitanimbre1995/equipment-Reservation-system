package com.example.equipment_reservation_system.services;

import com.example.equipment_reservation_system.dtos.EquipmentPoolResponseDto;
import com.example.equipment_reservation_system.entities.EquipmentInstance;
import com.example.equipment_reservation_system.entities.EquipmentPool;
import com.example.equipment_reservation_system.enums.EquipmentInstanceStatus;
import com.example.equipment_reservation_system.enums.EquipmentPoolStatus;
import com.example.equipment_reservation_system.repositories.EquipmentInstanceRepository;
import com.example.equipment_reservation_system.repositories.EquipmentPoolRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipmentServiceTest {

    @Mock
    private EquipmentInstanceRepository equipmentInstanceRepository;

    @Mock
    private EquipmentPoolRepository equipmentPoolRepository;

    @InjectMocks
    private EquipmentService equipmentService;

    private EquipmentPool hammerPool;
    private EquipmentPool drillPool;

    private EquipmentInstance hammer1;
    private EquipmentInstance hammer2;
    private EquipmentInstance drill1;

    @BeforeEach
    void setUp() {

        hammerPool = new EquipmentPool();
        hammerPool.setId(1L);
        hammerPool.setName("Hammers");
        hammerPool.setStatus(EquipmentPoolStatus.ACTIVE);

        drillPool = new EquipmentPool();
        drillPool.setId(2L);
        drillPool.setName("Drills");
        drillPool.setStatus(EquipmentPoolStatus.ACTIVE);

        hammer1 = new EquipmentInstance();
        hammer1.setId(10L);
        hammer1.setName("hammer1");
        hammer1.setPool(hammerPool);
        hammer1.setStatus(EquipmentInstanceStatus.ACTIVE);

        hammer2 = new EquipmentInstance();
        hammer2.setId(11L);
        hammer2.setName("hammer2");
        hammer2.setPool(hammerPool);
        hammer2.setStatus(EquipmentInstanceStatus.ACTIVE);

        drill1 = new EquipmentInstance();
        drill1.setId(20L);
        drill1.setName("drill1");
        drill1.setPool(drillPool);
        drill1.setStatus(EquipmentInstanceStatus.ACTIVE);
    }

    @Test
    void shouldReturnActivePoolsWithTheirInstances() {

        when(equipmentPoolRepository.findByStatus(
                EquipmentPoolStatus.ACTIVE
        )).thenReturn(List.of(hammerPool, drillPool));

        when(equipmentInstanceRepository.findByPoolStatusAndStatus(
                EquipmentPoolStatus.ACTIVE,
                EquipmentInstanceStatus.ACTIVE
        )).thenReturn(List.of(hammer1, hammer2, drill1));

        List<EquipmentPoolResponseDto> result =
                equipmentService.getAvailablePools();

        assertEquals(2, result.size());

        EquipmentPoolResponseDto hammerDto = result.get(0);
        EquipmentPoolResponseDto drillDto = result.get(1);

        assertEquals("Hammers", hammerDto.getName());
        assertEquals(2, hammerDto.getAvailableInstances().size());

        assertEquals("Drills", drillDto.getName());
        assertEquals(1, drillDto.getAvailableInstances().size());

        verify(equipmentPoolRepository)
                .findByStatus(EquipmentPoolStatus.ACTIVE);

        verify(equipmentInstanceRepository)
                .findByPoolStatusAndStatus(
                        EquipmentPoolStatus.ACTIVE,
                        EquipmentInstanceStatus.ACTIVE
                );
    }

    @Test
    void shouldReturnPoolsWithEmptyInstanceLists() {

        when(equipmentPoolRepository.findByStatus(
                EquipmentPoolStatus.ACTIVE
        )).thenReturn(List.of(hammerPool));

        when(equipmentInstanceRepository.findByPoolStatusAndStatus(
                EquipmentPoolStatus.ACTIVE,
                EquipmentInstanceStatus.ACTIVE
        )).thenReturn(List.of());

        List<EquipmentPoolResponseDto> result =
                equipmentService.getAvailablePools();

        assertEquals(1, result.size());
        assertEquals("Hammers", result.get(0).getName());
        assertNotNull(result.get(0).getAvailableInstances());
        assertTrue(result.get(0).getAvailableInstances().isEmpty());
    }

    @Test
    void shouldReturnEmptyListWhenNoActivePoolsExist() {

        when(equipmentPoolRepository.findByStatus(
                EquipmentPoolStatus.ACTIVE
        )).thenReturn(List.of());

        when(equipmentInstanceRepository.findByPoolStatusAndStatus(
                EquipmentPoolStatus.ACTIVE,
                EquipmentInstanceStatus.ACTIVE
        )).thenReturn(List.of());

        List<EquipmentPoolResponseDto> result =
                equipmentService.getAvailablePools();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldGroupInstancesUnderCorrectPools() {

        when(equipmentPoolRepository.findByStatus(
                EquipmentPoolStatus.ACTIVE
        )).thenReturn(List.of(hammerPool, drillPool));

        // Deliberately return instances in a mixed order
        when(equipmentInstanceRepository.findByPoolStatusAndStatus(
                EquipmentPoolStatus.ACTIVE,
                EquipmentInstanceStatus.ACTIVE
        )).thenReturn(List.of(drill1, hammer2, hammer1));

        List<EquipmentPoolResponseDto> result =
                equipmentService.getAvailablePools();

        assertEquals(2, result.size());

        assertEquals(
                2,
                result.get(0).getAvailableInstances().size()
        );

        assertEquals(
                1,
                result.get(1).getAvailableInstances().size()
        );
    }
}


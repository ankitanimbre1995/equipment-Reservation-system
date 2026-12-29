package com.example.equipment_reservation_system.services;

import com.example.equipment_reservation_system.dtos.EquipmentInstanceResponseDto;
import com.example.equipment_reservation_system.dtos.EquipmentPoolResponseDto;
import com.example.equipment_reservation_system.entities.EquipmentInstance;
import com.example.equipment_reservation_system.entities.EquipmentPool;
import com.example.equipment_reservation_system.enums.EquipmentInstanceStatus;
import com.example.equipment_reservation_system.enums.EquipmentPoolStatus;
import com.example.equipment_reservation_system.repositories.EquipmentInstanceRepository;
import com.example.equipment_reservation_system.repositories.EquipmentPoolRepository;
import com.example.equipment_reservation_system.utils.EntityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipmentService {

    public final EquipmentInstanceRepository equipmentInstanceRepository;
    public final EquipmentPoolRepository equipmentPoolRepository;

    public EquipmentService(EquipmentInstanceRepository equipmentInstanceRepository, EquipmentPoolRepository equipmentPoolRepository) {
        this.equipmentInstanceRepository = equipmentInstanceRepository;
        this.equipmentPoolRepository = equipmentPoolRepository;
    }

    @Transactional(readOnly = true)
    public List<EquipmentPoolResponseDto> getAvailablePools() {

        List<EquipmentPool> pools =
                equipmentPoolRepository.findByStatus(EquipmentPoolStatus.ACTIVE);

        List<EquipmentInstance> instances =
                equipmentInstanceRepository.findByPoolStatusAndStatus(
                        EquipmentPoolStatus.ACTIVE,
                        EquipmentInstanceStatus.ACTIVE
                );

        return pools.stream()
                .map(pool -> {
                    EquipmentPoolResponseDto dto =
                            EntityUtil.toDto(pool, EquipmentPoolResponseDto.class);

                    dto.setAvailableInstances(
                            instances.stream()
                                    .filter(instance ->
                                            instance.getPool().getId().equals(pool.getId())
                                    )
                                    .map(instance ->
                                            EntityUtil.toDto(
                                                    instance,
                                                    EquipmentInstanceResponseDto.class
                                            )
                                    )
                                    .toList()
                    );

                    return dto;
                })
                .toList();
    }
}

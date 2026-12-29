package com.example.equipment_reservation_system.services;

import com.example.equipment_reservation_system.dtos.ReservationRequestDto;
import com.example.equipment_reservation_system.dtos.ReservationResponseDto;
import com.example.equipment_reservation_system.entities.*;
import com.example.equipment_reservation_system.enums.EquipmentInstanceStatus;
import com.example.equipment_reservation_system.enums.EquipmentPoolStatus;
import com.example.equipment_reservation_system.enums.ReservationStatus;
import com.example.equipment_reservation_system.repositories.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class ReservationService {

    public final UserRepository userRepository;
    public final EquipmentPoolRepository equipmentPoolRepository;
    public final EquipmentInstanceRepository equipmentInstanceRepository;
    public final ReservationRepository reservationRepository;
    public final ReservationAllocationRepository allocationRepository;

    public ReservationService(UserRepository userRepository, EquipmentPoolRepository equipmentPoolRepository, EquipmentInstanceRepository equipmentInstanceRepository, ReservationRepository reservationRepository, ReservationAllocationRepository allocationRepository) {
        this.userRepository = userRepository;
        this.equipmentPoolRepository = equipmentPoolRepository;
        this.equipmentInstanceRepository = equipmentInstanceRepository;
        this.reservationRepository = reservationRepository;
        this.allocationRepository = allocationRepository;
    }

    @Transactional
    public ReservationResponseDto createReservation(
            ReservationRequestDto request) {

        // 1. Validate the requested time period
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End time must be after start time"
            );
        }

        // 2. Get the currently logged-in user
        String username = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        // 3. Find and lock the equipment pool
        EquipmentPool pool = equipmentPoolRepository
                .findByIdForUpdate(request.getPoolId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Equipment pool not found"
                ));

        if (pool.getStatus() != EquipmentPoolStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Equipment pool is not active"
            );
        }

        // 4. Find available physical equipment instances
        List<EquipmentInstance> availableInstances =
                equipmentInstanceRepository.findAvailableInstances(
                        pool.getId(),
                        EquipmentInstanceStatus.ACTIVE,
                        request.getStartTime(),
                        request.getEndTime()
                );

        // 5. Check whether enough instances are available
        if (availableInstances.size() < request.getQuantity()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Not enough equipment available for the requested period"
            );
        }

        // 6. Create ONE reservation
        Reservation reservation = new Reservation();

        reservation.setUser(user);
        reservation.setEquipmentPool(pool);
        reservation.setQuantity(request.getQuantity());
        reservation.setStartTime(request.getStartTime());
        reservation.setEndTime(request.getEndTime());
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setCreatedAt(Instant.now());

        reservation = reservationRepository.save(reservation);

        // 7. Allocate the requested number of physical instances
        Reservation finalReservation = reservation;
        List<ReservationAllocation> allocations =
                availableInstances.stream()
                        .limit(request.getQuantity())
                        .map(instance -> {
                            ReservationAllocation allocation =
                                    new ReservationAllocation();

                            allocation.setReservation(finalReservation);
                            allocation.setEquipmentInstance(instance);

                            return allocation;
                        })
                        .toList();

        allocationRepository.saveAll(allocations);

        // 8. Return response
        return mapToResponse(reservation);
    }

    @Transactional
    public void cancelReservation(Long reservationId) {

        // Get currently logged-in user
        String username = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        // Find reservation belonging to this user only
        Reservation reservation = reservationRepository
                .findByIdAndUserId(reservationId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Reservation not found"
                ));

        // Prevent cancelling an already cancelled reservation
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Reservation is already cancelled"
            );
        }

        // Change status instead of deleting the record
        reservation.setStatus(ReservationStatus.CANCELLED);

        reservationRepository.save(reservation);
    }

    private ReservationResponseDto mapToResponse(Reservation reservation) {

        return new ReservationResponseDto(
                reservation.getId(),
                reservation.getEquipmentPool().getId(),
                reservation.getEquipmentPool().getName(),
                reservation.getQuantity(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                reservation.getStatus(),
                reservation.getCreatedAt()
        );
    }
    @Transactional(readOnly = true)
    public List<ReservationResponseDto> getMyReservations() {

        // Get currently logged-in username
        String username = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        // Find logged-in user
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        // Get only this user's reservations
        List<Reservation> reservations =
                reservationRepository.findByUserId(user.getId());

        // Convert entities to DTOs
        return reservations.stream()
                .map(this::mapToResponse)
                .toList();
    }
}

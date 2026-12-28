package com.example.equipment_reservation_system.controllers;

import com.example.equipment_reservation_system.dtos.ReservationRequestDto;
import com.example.equipment_reservation_system.dtos.ReservationResponseDto;
import com.example.equipment_reservation_system.services.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {
    private final ReservationService reservationService;

    @PostMapping
    public ResponseEntity<ReservationResponseDto> create(
            @Valid @RequestBody ReservationRequestDto reservationRequestDto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(reservationService.createReservation(reservationRequestDto));
    }

    @GetMapping
    public ResponseEntity<List<ReservationResponseDto>> getMyReservations() {

        return ResponseEntity.ok(
                reservationService.getMyReservations()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponseDto> getById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                reservationService.getMyReservation(id));
            }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(
            @PathVariable Long id) {

        reservationService.cancelReservation(id);

        return ResponseEntity.noContent().build();
    }
}

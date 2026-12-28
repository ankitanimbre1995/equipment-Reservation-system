package com.example.equipment_reservation_system.services;

import com.example.equipment_reservation_system.dtos.ReservationRequestDto;
import com.example.equipment_reservation_system.dtos.ReservationResponseDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReservationService {

    public ReservationResponseDto getMyReservation(long id){
        return new ReservationResponseDto();

    }

    public List<ReservationResponseDto> getMyReservations() {
        return List.of(new ReservationResponseDto());
    }

    public ReservationResponseDto createReservation(ReservationRequestDto reservationRequestDto){
        return new ReservationResponseDto();
    }

    public void cancelReservation(Long id) {
    }
}

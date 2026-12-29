package com.example.equipment_reservation_system.services;

import com.example.equipment_reservation_system.dtos.NotificationResponseDto;
import com.example.equipment_reservation_system.entities.Notification;
import com.example.equipment_reservation_system.entities.Reservation;
import com.example.equipment_reservation_system.entities.ReservationAllocation;
import com.example.equipment_reservation_system.entities.User;
import com.example.equipment_reservation_system.repositories.NotificationRepository;
import com.example.equipment_reservation_system.repositories.ReservationAllocationRepository;
import com.example.equipment_reservation_system.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final ReservationAllocationRepository allocationRepository;

    // Get notifications belonging to logged-in user
    @Transactional(readOnly = true)
    public List<NotificationResponseDto> getMyNotifications() {

        User user = getLoggedInUser();

        List<Notification> notifications =
                notificationRepository
                        .findByUserIdOrderByCreatedAtDesc(user.getId());

        return notifications.stream()
                .map(this::mapToDto)
                .toList();
    }

    // Mark notification as read
    @Transactional
    public void markAsRead(Long notificationId) {

        User user = getLoggedInUser();

        Notification notification = notificationRepository
                .findByIdAndUserId(notificationId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notification not found"
                ));

        notification.setRead(true);

        notificationRepository.save(notification);
    }

    // Get currently authenticated user
    private User getLoggedInUser() {

        String username = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    // Convert entity to DTO
    private NotificationResponseDto mapToDto(Notification notification) {

        Reservation reservation = notification.getReservation();

        List<ReservationAllocation> allocations =
                allocationRepository.findByReservationId(reservation.getId());

        String instanceNames = allocations.stream()
                .map(allocation ->
                        allocation.getEquipmentInstance().getName())
                .collect(Collectors.joining(", "));

        return new NotificationResponseDto(
                notification.getId(),
                reservation.getId(),
                reservation.getEquipmentPool().getName(),
                reservation.getQuantity(),
                instanceNames,
                reservation.getStartTime(),
                reservation.getEndTime(),
                notification.getMessage(),
                reservation.getStatus(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}

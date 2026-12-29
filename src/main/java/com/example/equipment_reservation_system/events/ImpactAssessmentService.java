package com.example.equipment_reservation_system.events;

import com.example.equipment_reservation_system.entities.Notification;
import com.example.equipment_reservation_system.entities.Reservation;
import com.example.equipment_reservation_system.enums.ReservationStatus;
import com.example.equipment_reservation_system.repositories.NotificationRepository;
import com.example.equipment_reservation_system.repositories.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ImpactAssessmentService {
    private final ReservationRepository reservationRepository;
    private final NotificationRepository notificationRepository;

    @Transactional
    public void processMaintenanceImpact(MaintenanceScheduledEvent event) {

        // 1. Find reservations affected by maintenance
        List<Reservation> affectedReservations =
                reservationRepository.findAffectedReservations(
                        event.equipmentInstanceId(),
                        ReservationStatus.CONFIRMED,
                        event.startTime(),
                        event.endTime()
                );

        List<Notification> notifications = new ArrayList<>();

        // 2. Mark each affected reservation as AT_RISK
        for (Reservation reservation : affectedReservations) {

            reservation.setStatus(ReservationStatus.AT_RISK);

            // 3. Create notification for reservation owner
            Notification notification = new Notification();

            notification.setUser(reservation.getUser());
            notification.setReservation(reservation);
            notification.setMessage(
                    "Your reservation #" + reservation.getId()
                            + " is affected. Equipment instance "
                            + event.equipmentInstanceId()
                            + " is scheduled for maintenance from "
                            + event.startTime()
                            + " to "
                            + event.endTime()
                            + "."
            );
            notification.setRead(false);
            notification.setCreatedAt(Instant.now());

            notifications.add(notification);
        }

        // 4. Save notifications
        notificationRepository.saveAll(notifications);

        // Reservation status changes are persisted by JPA
        // because these entities are managed in this transaction.
    }
}

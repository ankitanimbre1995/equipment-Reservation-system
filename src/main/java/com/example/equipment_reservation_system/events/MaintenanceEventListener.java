package com.example.equipment_reservation_system.events;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class MaintenanceEventListener {
    private final ImpactAssessmentService impactAssessmentService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleMaintenanceScheduled(
            MaintenanceScheduledEvent event) {

        impactAssessmentService.processMaintenanceImpact(event);
    }
}

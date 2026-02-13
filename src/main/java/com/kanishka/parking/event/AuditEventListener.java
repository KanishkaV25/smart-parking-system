package com.kanishka.parking.event;

import com.kanishka.parking.model.AuditLog;
import com.kanishka.parking.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuditEventListener {

    private final AuditLogRepository auditLogRepository;

    @EventListener
    @Async
    public void handleParkingEvent(ParkingEvent event) {
        // Simulating async processing (e.g. could differ to a queue here)
        auditLogRepository.save(AuditLog.builder()
                .action(event.getAction())
                .username(event.getUsername())
                .details(event.getDetails())
                .build());
                
        System.out.println("[EVENT-LOG] " + event.getAction() + " event processed for " + event.getUsername());
    }
}

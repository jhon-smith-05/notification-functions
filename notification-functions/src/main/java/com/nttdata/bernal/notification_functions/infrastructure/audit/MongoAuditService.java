package com.nttdata.bernal.notification_functions.infrastructure.audit;

import com.nttdata.bernal.notification_functions.domain.model.AuditEvent;
import com.nttdata.bernal.notification_functions.domain.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MongoAuditService implements AuditService {

    // Aquí inyectarías tu repositorio MongoDB
    // private final AuditRepository auditRepository;

    @Override
    public void persist(AuditEvent event) {
        // auditRepository.save(event);
        System.out.printf("AUDIT persisted [%s] - %s | %s%n",
                event.getEventId(), event.getServiceOrigin(), event.getAction());
    }
}

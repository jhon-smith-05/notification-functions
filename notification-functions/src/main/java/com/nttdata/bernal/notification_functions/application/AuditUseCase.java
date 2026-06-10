package com.nttdata.bernal.notification_functions.application;

import com.nttdata.bernal.notification_functions.domain.model.AuditEvent;
import com.nttdata.bernal.notification_functions.domain.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuditUseCase {

    private final AuditService auditService;

    public void execute(AuditEvent event) {
        // Aquí puedes agregar validaciones, enriquecimiento del evento, etc.
        auditService.persist(event);
    }
}

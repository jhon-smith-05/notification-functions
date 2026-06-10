package com.nttdata.bernal.notification_functions.domain.service;

import com.nttdata.bernal.notification_functions.domain.model.AuditEvent;

public interface AuditService {
    void persist(AuditEvent event);
}

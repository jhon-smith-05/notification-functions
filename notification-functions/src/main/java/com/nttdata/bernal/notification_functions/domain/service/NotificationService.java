package com.nttdata.bernal.notification_functions.domain.service;

import com.nttdata.bernal.notification_functions.domain.model.NotificationMessage;

public interface NotificationService {
    void send(NotificationMessage message);
}

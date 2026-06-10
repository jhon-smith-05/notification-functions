package com.nttdata.bernal.notification_functions.infrastructure.notification;

import com.nttdata.bernal.notification_functions.domain.model.NotificationMessage;
import com.nttdata.bernal.notification_functions.domain.service.NotificationService;
import org.springframework.stereotype.Component;

@Component("EMAIL")
public class EmailNotificationService implements NotificationService {

    @Override
    public void send(NotificationMessage message) {
        // Lógica SendGrid / SES
        System.out.printf("EMAIL → customer %s: %s%n",
                message.getCustomerId(), message.getMessage());
    }
}

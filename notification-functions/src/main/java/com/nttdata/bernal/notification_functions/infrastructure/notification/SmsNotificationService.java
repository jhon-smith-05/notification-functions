package com.nttdata.bernal.notification_functions.infrastructure.notification;

import com.nttdata.bernal.notification_functions.domain.model.NotificationMessage;
import com.nttdata.bernal.notification_functions.domain.service.NotificationService;
import org.springframework.stereotype.Component;

@Component("SMS")
public class SmsNotificationService implements NotificationService {

    @Override
    public void send(NotificationMessage message) {
        // Lógica Twilio
        System.out.printf("SMS → customer %s: %s%n",
                message.getCustomerId(), message.getMessage());
    }
}
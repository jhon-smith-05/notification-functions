package com.nttdata.bernal.notification_functions.infrastructure.notification;

import com.nttdata.bernal.notification_functions.domain.model.NotificationMessage;
import com.nttdata.bernal.notification_functions.domain.service.NotificationService;
import org.springframework.stereotype.Component;

@Component("PUSH")
public class PushNotificationService implements NotificationService {

    @Override
    public void send(NotificationMessage message) {
        // Lógica FCM / APNs
        System.out.printf("PUSH → customer %s: %s%n",
                message.getCustomerId(), message.getMessage());
    }
}

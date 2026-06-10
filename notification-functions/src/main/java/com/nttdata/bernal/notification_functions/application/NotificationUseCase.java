package com.nttdata.bernal.notification_functions.application;

import com.nttdata.bernal.notification_functions.domain.model.NotificationMessage;
import com.nttdata.bernal.notification_functions.domain.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

public class NotificationUseCase {

    // Inyecta todas las implementaciones de NotificationService por su nombre
    private final Map<String, NotificationService> notificationServices;

    public NotificationUseCase(Map<String, NotificationService> notificationServices) {
        this.notificationServices = notificationServices;
    }

    public void execute(NotificationMessage message) {
        if (message == null) {
            System.out.println("WARNING: Received null notification message");
            return;
        }

        if (message.getChannel() == null || message.getChannel().isBlank()) {
            System.out.println("WARNING: Notification channel is null, defaulting to EMAIL");
            message.setChannel("EMAIL");
        }

        NotificationService service = notificationServices.get(message.getChannel());
        if (service == null) {
            System.out.println("WARNING: No handler for channel: " + message.getChannel());
            return;
        }
        service.send(message);
    }
}

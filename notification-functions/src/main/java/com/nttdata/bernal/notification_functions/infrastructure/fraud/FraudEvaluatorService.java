package com.nttdata.bernal.notification_functions.infrastructure.fraud;

import com.nttdata.bernal.notification_functions.domain.model.FraudAlert;
import com.nttdata.bernal.notification_functions.domain.service.FraudService;
import com.nttdata.bernal.notification_functions.domain.service.KafkaPublisherService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FraudEvaluatorService implements FraudService {

    private final KafkaPublisherService kafkaPublisher;

    @Override
    public void evaluate(FraudAlert alert) {
        System.out.printf("FRAUD evaluated [%s] - Type: %s | Severity: %s%n",
                alert.getAlertId(), alert.getAlertType(), alert.getSeverity());

        if ("CRITICAL".equals(alert.getSeverity()) ||
                "HIGH".equals(alert.getSeverity())) {
            escalate(alert);
        }
    }

    @Override
    public void escalate(FraudAlert alert) {
        // Notificar equipo de seguridad, bloquear cuenta, etc.
        kafkaPublisher.publish("fraud-escalations", alert);
        System.out.printf("FRAUD escalated [%s] - Customer: %s%n",
                alert.getAlertId(), alert.getCustomerId());
    }
}
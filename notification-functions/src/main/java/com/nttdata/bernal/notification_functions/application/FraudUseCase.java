package com.nttdata.bernal.notification_functions.application;

import com.nttdata.bernal.notification_functions.domain.model.FraudAlert;
import com.nttdata.bernal.notification_functions.domain.service.FraudService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FraudUseCase {

    private final FraudService fraudService;

    public void execute(FraudAlert alert) {
        fraudService.evaluate(alert);
    }
}

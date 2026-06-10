package com.nttdata.bernal.notification_functions.domain.service;

import com.nttdata.bernal.notification_functions.domain.model.FraudAlert;

public interface FraudService {
    void evaluate(FraudAlert alert);
    void escalate(FraudAlert alert);
}

package com.nttdata.bernal.notification_functions.domain.service;

public interface KafkaPublisherService {
    void publish(String topic, Object payload);
}

package com.nttdata.bernal.notification_functions.infrastructure.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nttdata.bernal.notification_functions.domain.service.KafkaPublisherService;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.stereotype.Component;

import java.util.Properties;

@Component
@RequiredArgsConstructor
public class KafkaPublisherServiceImpl implements KafkaPublisherService {

    private final ObjectMapper objectMapper;

    @Override
    public void publish(String topic, Object payload) {
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                System.getenv("KAFKA_BOOTSTRAP_SERVERS"));
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class.getName());

        try (KafkaProducer<String, String> producer = new KafkaProducer<>(props)) {
            String json = objectMapper.writeValueAsString(payload);
            producer.send(new ProducerRecord<>(topic, json));
        } catch (Exception e) {
            throw new RuntimeException("Error publishing to topic: " + topic, e);
        }
    }
}

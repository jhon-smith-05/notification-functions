package com.nttdata.bernal.notification_functions.infrastructure.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class KafkaMessageExtractor {
    private final ObjectMapper objectMapper;

    public KafkaMessageExtractor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String extract(String rawMessage) throws Exception {
        KafkaMessageWrapper wrapper =
                objectMapper.readValue(rawMessage, KafkaMessageWrapper.class);

        String encodedValue = wrapper.getValue();

        // Quitar comillas externas si las tiene
        if (encodedValue.startsWith("\"")) {
            encodedValue = encodedValue.substring(1, encodedValue.length() - 1);
        }

        // Decodificar Base64
        byte[] decoded = Base64.getDecoder().decode(encodedValue);
        return new String(decoded, StandardCharsets.UTF_8);
    }
}

package com.nttdata.bernal.notification_functions.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)  // ← Ignorar campos desconocidos
public class AuditEvent {
    private String eventId;
    private String serviceOrigin;  // customer-service, account-service, credit-service
    private String action;         // CREATE, UPDATE, DELETE, LOGIN
    private String entityId;
    private String userId;
    private LocalDateTime timestamp;
    private Map<String, Object> metadata;
}

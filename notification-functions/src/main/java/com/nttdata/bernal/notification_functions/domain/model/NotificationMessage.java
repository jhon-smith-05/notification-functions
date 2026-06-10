package com.nttdata.bernal.notification_functions.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)  // ← Ignorar campos desconocidos
public class NotificationMessage {
    private String customerId;
    private String accountId;
    private String type;       // TRANSACTION, ALERT, INFO
    private String channel;    // EMAIL, SMS, PUSH
    private String message;
    private LocalDateTime timestamp;
}

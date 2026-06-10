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
public class FraudAlert {
    private String alertId;
    private String customerId;
    private String accountId;
    private String alertType;      // UNUSUAL_LOCATION, HIGH_AMOUNT, MULTIPLE_ATTEMPTS
    private Double transactionAmount;
    private String severity;       // LOW, MEDIUM, HIGH, CRITICAL
    private LocalDateTime timestamp;
}

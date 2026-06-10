package com.nttdata.bernal.notification_functions.infrastructure.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KafkaMessageWrapper {
    @JsonProperty("Offset")
    private Long offset;
    @JsonProperty("Partition")
    private Integer partition;
    @JsonProperty("Topic")
    private String topic;
    @JsonProperty("Timestamp")
    private String timestamp;
    @JsonProperty("Value")
    private String value;
    @JsonProperty("Key")
    private String key;
}

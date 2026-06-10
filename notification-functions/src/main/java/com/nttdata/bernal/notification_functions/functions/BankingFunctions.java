package com.nttdata.bernal.notification_functions.functions;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.microsoft.azure.functions.*;
import com.microsoft.azure.functions.annotation.*;
import com.nttdata.bernal.notification_functions.application.AuditUseCase;
import com.nttdata.bernal.notification_functions.application.FraudUseCase;
import com.nttdata.bernal.notification_functions.application.NotificationUseCase;
import com.nttdata.bernal.notification_functions.domain.model.AuditEvent;
import com.nttdata.bernal.notification_functions.domain.model.FraudAlert;
import com.nttdata.bernal.notification_functions.domain.model.NotificationMessage;
import com.nttdata.bernal.notification_functions.domain.service.KafkaPublisherService;
import com.nttdata.bernal.notification_functions.infrastructure.audit.MongoAuditService;
import com.nttdata.bernal.notification_functions.infrastructure.fraud.FraudEvaluatorService;
import com.nttdata.bernal.notification_functions.infrastructure.kafka.KafkaMessageExtractor;
import com.nttdata.bernal.notification_functions.infrastructure.kafka.KafkaPublisherServiceImpl;
import com.nttdata.bernal.notification_functions.infrastructure.notification.EmailNotificationService;
import com.nttdata.bernal.notification_functions.infrastructure.notification.PushNotificationService;
import com.nttdata.bernal.notification_functions.infrastructure.notification.SmsNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class BankingFunctions {

    private final NotificationUseCase notificationUseCase;
    private final AuditUseCase auditUseCase;
    private final FraudUseCase fraudUseCase;
    private final KafkaPublisherService kafkaPublisher;
    private final ObjectMapper objectMapper;
    private final KafkaMessageExtractor kafkaExtractor;

    public BankingFunctions() {
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                // Ignorar campos desconocidos
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                // Aceptar campos null sin fallar
                .configure(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES, false);

        this.kafkaExtractor = new KafkaMessageExtractor(this.objectMapper);

        KafkaPublisherService kafkaPublisher = new KafkaPublisherServiceImpl(this.objectMapper);
        this.kafkaPublisher = kafkaPublisher;

        this.notificationUseCase = new NotificationUseCase(Map.of(
                "EMAIL", new EmailNotificationService(),
                "SMS",   new SmsNotificationService(),
                "PUSH",  new PushNotificationService()
        ));

        this.auditUseCase   = new AuditUseCase(new MongoAuditService());
        this.fraudUseCase   = new FraudUseCase(new FraudEvaluatorService(kafkaPublisher));
    }

    @FunctionName("healthCheck")
    public HttpResponseMessage healthCheck(
            @HttpTrigger(
                    name = "request", methods = {HttpMethod.GET},
                    route = "health", authLevel = AuthorizationLevel.ANONYMOUS)
            HttpRequestMessage<Optional<String>> request,
            ExecutionContext context) {

        return request.createResponseBuilder(HttpStatus.OK)
                .header("Content-Type", "application/json")
                .body(Map.of("status", "UP", "service", "banking-functions"))
                .build();
    }

    @FunctionName("sendBankingNotification")
    public void sendBankingNotification(
            @KafkaTrigger(
                    name = "notification", topic = "banking-notifications",
                    brokerList = "%KAFKA_BOOTSTRAP_SERVERS%",
                    consumerGroup = "banking-functions-group", dataType = "string")
            String message, ExecutionContext context) {

        try {
            String json = kafkaExtractor.extract(message);
            context.getLogger().info("Decoded notification: " + json);

            NotificationMessage notification =
                    objectMapper.readValue(json, NotificationMessage.class);
            notificationUseCase.execute(notification);

        } catch (Exception e) {
            context.getLogger().severe("Error in sendBankingNotification: " + e.getMessage());
        }
    }

    @FunctionName("registerAuditEvent")
    public void registerAuditEvent(
            @KafkaTrigger(
                    name = "auditEvent", topic = "audit-events",
                    brokerList = "%KAFKA_BOOTSTRAP_SERVERS%",
                    consumerGroup = "audit-functions-group", dataType = "string")
            String message, ExecutionContext context) {

        try {
            String json =  kafkaExtractor.extract(message);
            context.getLogger().info("Decoded audit event: " + json);

            AuditEvent event = objectMapper.readValue(json, AuditEvent.class);
            auditUseCase.execute(event);

        } catch (Exception e) {
            context.getLogger().severe("Error in registerAuditEvent: " + e.getMessage());
        }
    }

    @FunctionName("evaluateFraudAlert")
    public void evaluateFraudAlert(
            @KafkaTrigger(
                    name = "fraudAlert", topic = "fraud-alerts",
                    brokerList = "%KAFKA_BOOTSTRAP_SERVERS%",
                    consumerGroup = "fraud-functions-group", dataType = "string")
            String message, ExecutionContext context) {

        try {
            String json = kafkaExtractor.extract(message);
            context.getLogger().info("Decoded fraud alert: " + json);

            FraudAlert alert = objectMapper.readValue(json, FraudAlert.class);
            fraudUseCase.execute(alert);

        } catch (Exception e) {
            context.getLogger().severe("Error in evaluateFraudAlert: " + e.getMessage());
        }
    }

    @FunctionName("processMonthlyMaintenanceFees")
    public void processMonthlyMaintenanceFees(
            @TimerTrigger(name = "timer", schedule = "0 0 2 1 * *")
            String timer, ExecutionContext context) {

        context.getLogger().info("Processing monthly fees at " + LocalDateTime.now());
        kafkaPublisher.publish("maintenance-jobs",
                Map.of("job", "MONTHLY_FEES", "timestamp", LocalDateTime.now().toString()));
    }

    @FunctionName("runNightlyReconciliation")
    public void runNightlyReconciliation(
            @TimerTrigger(name = "timer", schedule = "0 0 1 * * *")
            String timer, ExecutionContext context) {

        context.getLogger().info("Running reconciliation at " + LocalDateTime.now());
        kafkaPublisher.publish("maintenance-jobs",
                Map.of("job", "RECONCILIATION", "timestamp", LocalDateTime.now().toString()));
    }

    @FunctionName("generateDailyBankingReport")
    public void generateDailyBankingReport(
            @TimerTrigger(name = "timer", schedule = "0 30 1 * * *")
            String timer, ExecutionContext context) {

        context.getLogger().info("Generating daily report at " + LocalDateTime.now());
        kafkaPublisher.publish("maintenance-jobs",
                Map.of("job", "DAILY_REPORT", "timestamp", LocalDateTime.now().toString()));
    }
}
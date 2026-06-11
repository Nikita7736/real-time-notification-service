package com.notifications.realtime.config;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final String KAFKA_UNAVAILABLE_MESSAGE =
            "Cannot publish to Kafka. Ensure the broker is reachable at the configured bootstrap servers "
                    + "(default localhost:9092). From repo root: cd infrastructure && docker compose up -d zookeeper kafka redis";

    @ExceptionHandler(org.springframework.kafka.KafkaException.class)
    public ResponseEntity<Map<String, String>> handleSpringKafka(org.springframework.kafka.KafkaException ex) {
        return kafkaUnavailable(ex);
    }

    /**
     * Producer send failures often surface as apache {@link org.apache.kafka.common.KafkaException}
     * subclasses (for example {@link org.apache.kafka.common.errors.TimeoutException}).
     */
    @ExceptionHandler(org.apache.kafka.common.KafkaException.class)
    public ResponseEntity<Map<String, String>> handleApacheKafka(org.apache.kafka.common.KafkaException ex) {
        return kafkaUnavailable(ex);
    }

    private static ResponseEntity<Map<String, String>> kafkaUnavailable(Throwable ex) {
        Throwable detail = ex.getCause() != null ? ex.getCause() : ex;
        String causeLine = detail.getClass().getSimpleName() + ": " + detail.getMessage();
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", "kafka_unavailable", "message", KAFKA_UNAVAILABLE_MESSAGE, "cause", causeLine));
    }
}

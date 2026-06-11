package com.notifications.realtime.metrics;

import com.notifications.realtime.session.SessionRegistryService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.time.Duration;
import org.springframework.stereotype.Component;

@Component
public class GatewayMetrics {

    private final Counter websocketConnects;
    private final Counter websocketDisconnects;
    private final Counter notificationsDelivered;
    private final Counter notificationsDropped;
    private final Counter ingressPublished;
    private final Counter kafkaConsumed;
    private final Counter redisPublished;
    private final Counter redisConsumed;
    private final Timer deliveryLatency;

    public GatewayMetrics(MeterRegistry meterRegistry, SessionRegistryService sessionRegistryService) {
        this.websocketConnects = Counter.builder("notification.websocket.connects.total")
                .description("Total number of WebSocket connect frames")
                .register(meterRegistry);
        this.websocketDisconnects = Counter.builder("notification.websocket.disconnects.total")
                .description("Total number of WebSocket disconnect frames")
                .register(meterRegistry);
        this.notificationsDelivered = Counter.builder("notification.delivery.success.total")
                .description("Total number of notifications delivered")
                .register(meterRegistry);
        this.notificationsDropped = Counter.builder("notification.delivery.dropped.total")
                .description("Total number of notifications dropped due to no session")
                .register(meterRegistry);
        this.ingressPublished = Counter.builder("notification.ingress.published.total")
                .description("Total notifications published to Kafka")
                .register(meterRegistry);
        this.kafkaConsumed = Counter.builder("notification.kafka.consumed.total")
                .description("Total notifications consumed from Kafka")
                .register(meterRegistry);
        this.redisPublished = Counter.builder("notification.redis.published.total")
                .description("Total notifications published to Redis fanout channel")
                .register(meterRegistry);
        this.redisConsumed = Counter.builder("notification.redis.consumed.total")
                .description("Total notifications consumed from Redis fanout channel")
                .register(meterRegistry);
        this.deliveryLatency = Timer.builder("notification.delivery.latency")
                .description("End-to-end latency from event creation to websocket dispatch")
                .register(meterRegistry);

        Gauge.builder("notification.websocket.connections.active", sessionRegistryService, SessionRegistryService::activeConnectionCount)
                .description("Current active WebSocket session count")
                .register(meterRegistry);
    }

    public void incrementConnects() {
        websocketConnects.increment();
    }

    public void incrementDisconnects() {
        websocketDisconnects.increment();
    }

    public void incrementDeliveredMessages() {
        notificationsDelivered.increment();
    }

    public void incrementDroppedMessages() {
        notificationsDropped.increment();
    }

    public void incrementIngressPublished() {
        ingressPublished.increment();
    }

    public void incrementKafkaConsumed() {
        kafkaConsumed.increment();
    }

    public void incrementRedisPublished() {
        redisPublished.increment();
    }

    public void incrementRedisConsumed() {
        redisConsumed.increment();
    }

    public void recordDeliveryLatency(Duration duration) {
        if (!duration.isNegative()) {
            deliveryLatency.record(duration);
        }
    }
}

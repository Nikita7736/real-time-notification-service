package com.notifications.realtime.kafka;

import com.notifications.realtime.metrics.GatewayMetrics;
import com.notifications.realtime.notification.dto.NotificationEventDto;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationEventProducer {

    private final KafkaTemplate<String, NotificationEventDto> kafkaTemplate;
    private final GatewayMetrics gatewayMetrics;

    public NotificationEventProducer(KafkaTemplate<String, NotificationEventDto> kafkaTemplate, GatewayMetrics gatewayMetrics) {
        this.kafkaTemplate = kafkaTemplate;
        this.gatewayMetrics = gatewayMetrics;
    }

    public void publish(NotificationEventDto event) {
        String partitionKey = event.targetUserId() != null && !event.targetUserId().isBlank()
                ? "user:" + event.targetUserId()
                : "topic:" + (event.topicKeys() == null || event.topicKeys().isEmpty() ? "general" : event.topicKeys().get(0));

        kafkaTemplate.send(KafkaTopics.NOTIFICATION_EVENTS, partitionKey, event);
        gatewayMetrics.incrementIngressPublished();
    }
}

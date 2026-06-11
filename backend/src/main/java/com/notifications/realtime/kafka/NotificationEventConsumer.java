package com.notifications.realtime.kafka;

import com.notifications.realtime.dispatch.NotificationDispatchService;
import com.notifications.realtime.metrics.GatewayMetrics;
import com.notifications.realtime.notification.dto.NotificationEventDto;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationEventConsumer {

    private final NotificationDispatchService notificationDispatchService;
    private final GatewayMetrics gatewayMetrics;

    public NotificationEventConsumer(
            NotificationDispatchService notificationDispatchService,
            GatewayMetrics gatewayMetrics
    ) {
        this.notificationDispatchService = notificationDispatchService;
        this.gatewayMetrics = gatewayMetrics;
    }

    @KafkaListener(
            topics = KafkaTopics.NOTIFICATION_EVENTS,
            groupId = "${app.kafka.consumer-group}"
    )
    public void consume(NotificationEventDto event) {
        gatewayMetrics.incrementKafkaConsumed();
        notificationDispatchService.dispatch(event);
    }
}

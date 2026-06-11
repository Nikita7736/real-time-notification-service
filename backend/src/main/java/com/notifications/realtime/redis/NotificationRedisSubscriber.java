package com.notifications.realtime.redis;

import com.notifications.realtime.metrics.GatewayMetrics;
import com.notifications.realtime.notification.NotificationDeliveryService;
import com.notifications.realtime.notification.dto.NotificationEventDto;
import org.springframework.stereotype.Service;

@Service
public class NotificationRedisSubscriber {

    private final NotificationDeliveryService notificationDeliveryService;
    private final GatewayMetrics gatewayMetrics;

    public NotificationRedisSubscriber(
            NotificationDeliveryService notificationDeliveryService,
            GatewayMetrics gatewayMetrics
    ) {
        this.notificationDeliveryService = notificationDeliveryService;
        this.gatewayMetrics = gatewayMetrics;
    }

    public void onMessage(NotificationEventDto event, String channel) {
        gatewayMetrics.incrementRedisConsumed();
        notificationDeliveryService.deliverFromEvent(event);
    }
}

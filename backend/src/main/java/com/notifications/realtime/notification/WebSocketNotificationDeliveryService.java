package com.notifications.realtime.notification;

import com.notifications.realtime.metrics.GatewayMetrics;
import com.notifications.realtime.notification.dto.NotificationEventDto;
import com.notifications.realtime.notification.dto.NotificationMessageDto;
import com.notifications.realtime.session.SessionRegistryService;
import com.notifications.realtime.subscription.SubscriptionRegistryService;
import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class WebSocketNotificationDeliveryService implements NotificationDeliveryService {

    private final SimpMessagingTemplate messagingTemplate;
    private final SessionRegistryService sessionRegistryService;
    private final SubscriptionRegistryService subscriptionRegistryService;
    private final GatewayMetrics gatewayMetrics;

    public WebSocketNotificationDeliveryService(
            SimpMessagingTemplate messagingTemplate,
            SessionRegistryService sessionRegistryService,
            SubscriptionRegistryService subscriptionRegistryService,
            GatewayMetrics gatewayMetrics
    ) {
        this.messagingTemplate = messagingTemplate;
        this.sessionRegistryService = sessionRegistryService;
        this.subscriptionRegistryService = subscriptionRegistryService;
        this.gatewayMetrics = gatewayMetrics;
    }

    @Override
    public void deliverFromEvent(NotificationEventDto event) {
        Set<String> recipients = new HashSet<>();
        if (event.targetUserId() != null && !event.targetUserId().isBlank()) {
            recipients.add(event.targetUserId());
        }
        if (event.topicKeys() != null) {
            for (String topicKey : event.topicKeys()) {
                recipients.addAll(subscriptionRegistryService.subscribers(topicKey));
            }
        }

        NotificationMessageDto outbound = new NotificationMessageDto(
                event.eventId(),
                "",
                event.notificationType(),
                event.title(),
                event.body(),
                event.eventCreatedAt(),
                event.metadata()
        );
        Duration latency = Duration.between(event.eventCreatedAt(), Instant.now());

        for (String userId : recipients) {
            int activeSessions = sessionRegistryService.getActiveSessions(userId).size();
            if (activeSessions == 0) {
                gatewayMetrics.incrementDroppedMessages();
                continue;
            }

            NotificationMessageDto userScoped = new NotificationMessageDto(
                    outbound.notificationId(),
                    userId,
                    outbound.type(),
                    outbound.title(),
                    outbound.body(),
                    outbound.createdAt(),
                    outbound.metadata()
            );
            messagingTemplate.convertAndSendToUser(userId, "/queue/notifications", userScoped);
            gatewayMetrics.incrementDeliveredMessages();
            gatewayMetrics.recordDeliveryLatency(latency);
        }
    }
}

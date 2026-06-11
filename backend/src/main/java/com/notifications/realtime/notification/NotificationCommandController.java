package com.notifications.realtime.notification;

import com.notifications.realtime.kafka.NotificationEventProducer;
import com.notifications.realtime.notification.dto.NotificationEventDto;
import com.notifications.realtime.notification.dto.PublishNotificationRequest;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.Collections;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationCommandController {

    private static final String SCHEMA_VERSION = "v1";

    private final NotificationEventProducer notificationEventProducer;

    public NotificationCommandController(NotificationEventProducer notificationEventProducer) {
        this.notificationEventProducer = notificationEventProducer;
    }

    @PostMapping("/publish")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void publish(@Valid @RequestBody PublishNotificationRequest request) {
        NotificationEventDto event = new NotificationEventDto(
                UUID.randomUUID().toString(),
                SCHEMA_VERSION,
                "notification-gateway",
                "NOTIFICATION_CREATED",
                Instant.now(),
                request.targetUserId(),
                request.topicKeys() == null ? Collections.emptyList() : request.topicKeys(),
                request.notificationType(),
                request.title(),
                request.body(),
                request.metadata()
        );
        notificationEventProducer.publish(event);
    }
}

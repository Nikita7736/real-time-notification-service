package com.notifications.realtime.notification.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record NotificationEventDto(
        String eventId,
        String schemaVersion,
        String sourceService,
        String eventType,
        Instant eventCreatedAt,
        String targetUserId,
        List<String> topicKeys,
        String notificationType,
        String title,
        String body,
        Map<String, Object> metadata
) {}

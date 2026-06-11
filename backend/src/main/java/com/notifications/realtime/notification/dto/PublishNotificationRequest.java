package com.notifications.realtime.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Map;

public record PublishNotificationRequest(
        String targetUserId,
        List<String> topicKeys,
        @NotBlank String notificationType,
        @NotBlank String title,
        @NotBlank String body,
        @NotEmpty Map<String, Object> metadata
) {}

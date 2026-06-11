package com.notifications.realtime.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Map;

public record NotificationMessageDto(
        @NotBlank String notificationId,
        @NotBlank String userId,
        @NotBlank String type,
        @NotBlank String title,
        @NotBlank String body,
        @NotNull Instant createdAt,
        @NotNull Map<String, Object> metadata
) {}

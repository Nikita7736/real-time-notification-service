package com.notifications.realtime.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

public record SendNotificationRequest(
        @NotBlank String userId,
        @NotBlank String type,
        @NotBlank String title,
        @NotBlank String body,
        @NotNull Map<String, Object> metadata
) {}

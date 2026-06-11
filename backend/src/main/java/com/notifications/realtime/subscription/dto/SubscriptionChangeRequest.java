package com.notifications.realtime.subscription.dto;

import jakarta.validation.constraints.NotBlank;

public record SubscriptionChangeRequest(
        @NotBlank String userId,
        @NotBlank String topicKey
) {}

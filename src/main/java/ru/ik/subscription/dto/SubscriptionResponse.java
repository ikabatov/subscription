package ru.ik.subscription.dto;

import ru.ik.subscription.entity.SubscriptionType;

import java.time.OffsetDateTime;

public record SubscriptionResponse(
        String login,
        SubscriptionType type,
        OffsetDateTime expiresAt
) {
}

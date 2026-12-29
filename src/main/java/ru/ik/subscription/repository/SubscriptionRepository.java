package ru.ik.subscription.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ik.subscription.entity.Subscription;
import ru.ik.subscription.entity.SubscriptionType;

import java.time.OffsetDateTime;
import java.util.List;

public interface SubscriptionRepository extends JpaRepository<Subscription, String> {
    List<Subscription> findByTypeAndExpiresAtBefore(SubscriptionType type, OffsetDateTime now);
}

package ru.ik.subscription.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ik.subscription.entity.Subscription;

public interface SubscriptionRepository extends JpaRepository<Subscription, String> {
}

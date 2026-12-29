package ru.ik.subscription.scheduler;

import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.ik.subscription.service.SubscriptionService;

@Component
@RequiredArgsConstructor
public class SubscriptionExpirationScheduler {

    private final SubscriptionService subscriptionService;

    @Scheduled(fixedDelay = 10000)
    @SchedulerLock(name = "expireSubscriptions", lockAtLeastFor = "PT5S", lockAtMostFor = "PT45S")
    public void expireSubscriptions() {
        subscriptionService.expireSubscriptions();
    }
}

package ru.ik.subscription.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ik.subscription.dto.SubscriptionResponse;
import ru.ik.subscription.entity.Outbox;
import ru.ik.subscription.entity.Subscription;
import ru.ik.subscription.entity.SubscriptionType;
import ru.ik.subscription.event.SubscriptionExpiredEvent;
import ru.ik.subscription.exception.SubscriptionNotFoundException;
import ru.ik.subscription.mapper.SubscriptionMapper;
import ru.ik.subscription.repository.OutboxRepository;
import ru.ik.subscription.repository.SubscriptionRepository;
import tools.jackson.databind.json.JsonMapper;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionService {

    private final SubscriptionRepository subRepository;
    private final OutboxRepository outboxRepository;
    private final SubscriptionMapper mapper;
    private final JsonMapper jsonMapper;

    @Transactional(readOnly = true)
    public SubscriptionResponse getByLogin(String login) {
        Subscription subscription = subRepository.findById(login).orElseThrow(
                () -> {
                    log.warn("Подписка не найдена для login={}", login);
                    return new SubscriptionNotFoundException("Подписка не найдена: " + login);
                });
        return mapper.toDto(subscription);
    }

    @Transactional
    public void expireSubscriptions() {
        List<Subscription> expired = subRepository.findByTypeAndExpiresAtBefore(SubscriptionType.PAID, OffsetDateTime.now());
        for (Subscription sub : expired) {
            sub.setType(SubscriptionType.FREE);
            sub.setExpiresAt(null);
            subRepository.save(sub);

            SubscriptionExpiredEvent event = new SubscriptionExpiredEvent(sub.getLogin());

            Outbox outbox = new Outbox();
            outbox.setId(UUID.randomUUID());
            outbox.setAggregate("subscription");
            outbox.setPayload(jsonMapper.writeValueAsString(event));
            outboxRepository.save(outbox);
            log.info("Подписка истекла, переведена на FREE: login={}", sub.getLogin());
        }
    }
}

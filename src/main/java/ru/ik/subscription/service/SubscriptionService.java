package ru.ik.subscription.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.ik.subscription.dto.SubscriptionResponse;
import ru.ik.subscription.entity.Subscription;
import ru.ik.subscription.exception.SubscriptionNotFoundException;
import ru.ik.subscription.mapper.SubscriptionMapper;
import ru.ik.subscription.repository.SubscriptionRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionService {

    private final SubscriptionRepository subRepository;
    private final SubscriptionMapper mapper;

    public SubscriptionResponse getByLogin(String login) {
        Subscription subscription = subRepository.findById(login).orElseThrow(
                () -> {
                    log.warn("Подписка не найдена для login={}", login);
                    return new SubscriptionNotFoundException("Подписка не найдена: " + login);
                });
        return mapper.toDto(subscription);
    }
}

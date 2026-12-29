package ru.ik.subscription.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.ik.subscription.dto.SubscriptionResponse;
import ru.ik.subscription.service.SubscriptionService;

@RestController
@RequestMapping("/api/v1/subscriptions")
@Tag(name = "Subscription", description = "Управление подпиской")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @GetMapping("/{login}")
    public SubscriptionResponse getSubscription(@PathVariable String login) {
        return subscriptionService.getByLogin(login);
    }


}

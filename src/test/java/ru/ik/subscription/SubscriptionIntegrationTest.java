package ru.ik.subscription;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import ru.ik.subscription.entity.Outbox;
import ru.ik.subscription.entity.Subscription;
import ru.ik.subscription.entity.SubscriptionType;
import ru.ik.subscription.event.SubscriptionExpiredEvent;
import ru.ik.subscription.repository.OutboxRepository;
import ru.ik.subscription.repository.SubscriptionRepository;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SubscriptionIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private OutboxRepository outboxRepository;

    @BeforeEach
    void setUp() {
        outboxRepository.deleteAll();
        subscriptionRepository.deleteAll();
    }

    @Test
    void shouldReturnSubscriptionByLogin() throws Exception {
        OffsetDateTime expiresAt = OffsetDateTime.parse("2030-01-01T12:30:45Z");

        subscriptionRepository.save(createSubscription("teefa", SubscriptionType.PAID, expiresAt));

        mockMvc.perform(get("/api/v1/subscriptions/teefa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("teefa"))
                .andExpect(jsonPath("$.type").value("PAID"))
                .andExpect(jsonPath("$.expiresAt").value("2030-01-01T12:30:45Z"));
    }

    @Test
    void shouldReturnNotFoundWhenSubscriptionDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/v1/subscriptions/unknown"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("unknown")));
    }

    @Test
    void shouldExpirePaidSubscriptionAndPublishOutboxEvent() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        subscriptionRepository.saveAll(List.of(
                createSubscription("teefa", SubscriptionType.PAID, now.minusMinutes(5)),
                createSubscription("active-user", SubscriptionType.PAID, now.plusDays(10)),
                createSubscription("free-user", SubscriptionType.FREE, null)
        ));

        await().atMost(Duration.ofSeconds(25)).untilAsserted(() -> {
            Subscription expired = subscriptionRepository.findById("teefa").orElseThrow();
            assertThat(expired.getType()).isEqualTo(SubscriptionType.FREE);
            assertThat(expired.getExpiresAt()).isNull();

            List<Outbox> events = outboxRepository.findAll();
            assertThat(events).hasSize(1);
            assertThat(events.getFirst().getPublishedAt()).isNotNull();
        });

        Outbox published = outboxRepository.findAll().getFirst();
        SubscriptionExpiredEvent event = jsonMapper.readValue(published.getPayload(), SubscriptionExpiredEvent.class);
        assertThat(event.login()).isEqualTo("teefa");

        Subscription stillActive = subscriptionRepository.findById("active-user").orElseThrow();
        assertThat(stillActive.getType()).isEqualTo(SubscriptionType.PAID);
        assertThat(stillActive.getExpiresAt()).isNotNull();

        Subscription stillFree = subscriptionRepository.findById("free-user").orElseThrow();
        assertThat(stillFree.getType()).isEqualTo(SubscriptionType.FREE);
    }

    private Subscription createSubscription(String login, SubscriptionType type, OffsetDateTime expiresAt) {
        Subscription subscription = new Subscription();
        subscription.setLogin(login);
        subscription.setType(type);
        subscription.setExpiresAt(expiresAt);
        return subscription;
    }
}

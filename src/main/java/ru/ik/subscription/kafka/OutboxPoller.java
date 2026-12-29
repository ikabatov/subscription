package ru.ik.subscription.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.ik.subscription.entity.Outbox;
import ru.ik.subscription.repository.OutboxRepository;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class OutboxPoller {

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${app.kafka.topics.subscription-expired}")
    private String topic;

    @Scheduled(fixedDelay = 10000)
    @SchedulerLock(name = "outboxPoller", lockAtLeastFor = "PT5S", lockAtMostFor = "PT45S")
    public void publish() {
        List<Outbox> events = outboxRepository.findByPublishedAtIsNullOrderByCreatedAtAsc();

        for (Outbox event : events) {
            try {
                kafkaTemplate.send(topic, event.getId().toString(), event.getPayload()).get();
                event.setPublishedAt(OffsetDateTime.now());
                outboxRepository.save(event);
                log.info("Событие отправлено в Kafka: id={}, topic={}", event.getId(), topic);
            } catch (Exception ex) {
                log.error("Не удалось отправить событие id={}", event.getId(), ex);
                break;
            }
        }
    }
}

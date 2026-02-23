package user.outbox.Kafka.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import user.outbox.Kafka.retryBudget.RetryBudget;
import user.outbox.model.Outbox;
import user.outbox.repository.OutboxRepository;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;


@Component
@Slf4j
@RequiredArgsConstructor
public class OutboxEventPublisher {

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final TransactionTemplate transactionTemplate;
    private final RetryBudget retryBudget;

    @Value("${outbox.publisher.batch-size}")
    private Integer batchSize;


    @Scheduled(fixedDelayString = "${outbox.publisher.fixed-delay-ms}")
    public void publishOutboxEvents() {
        log.info("Start scheduled process ......");

        List<Outbox> messages = outboxRepository.findUnprocessedMessages(batchSize);

        if (messages.isEmpty()) {
            log.debug("Publishing {} outbox messages", messages.size());
            return;
        }

        List<CompletableFuture<UUID>> sendFutures =
                messages.stream()
                        .map(this::sendToKafka)
                        .collect(Collectors.toList());

        CompletableFuture<Void> allFutures = CompletableFuture.allOf(sendFutures.toArray(new CompletableFuture[0]));


        try {
            allFutures.get(30, TimeUnit.SECONDS);

            List<UUID> sendId = sendFutures.stream()
                    .map(future -> {
                        try {
                            return future.get();
                        } catch (Exception e) {
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            if (!sendId.isEmpty()) {
                markAsProcessed(sendId);
            }

        } catch (TimeoutException e) {
            log.error("Timeout while processing messages", e);
        } catch (
                Exception e) {
            log.error("Error sending to Kafka: {}", e.getMessage());
        } finally {
            log.debug("Message processing completed");
        }
    }

    private CompletableFuture<UUID> sendToKafka(Outbox message) {
        if (!retryBudget.canRetry()) {
            log.warn("Retry budget exhausted for message {}", message.getId());
            return CompletableFuture.completedFuture(null);

        }

        return kafkaTemplate.send(
                        MessageBuilder
                                .withPayload(message.getPayload())
                                .setHeader(KafkaHeaders.TOPIC, message.getEventType())
                                .setHeader(KafkaHeaders.KEY, message.getAggregateId().toString())
                                .setHeader("event-id", message.getId().toString())
                                .setHeader("aggregate-id", message.getAggregateId().toString())
                                .build()
                ).thenApply(result -> {
                    retryBudget.recordSuccess();
                    log.info("Message {} sent: partition={}", message.getId(), result.getRecordMetadata().partition());
                    return message.getId();
                })
                .exceptionally(ex -> {
                    retryBudget.recordFailure();
                    log.error("Failed to sent message {}", ex.getMessage());
                    return null;
                });
    }

    public void markAsProcessed(List<UUID> ids) {
        transactionTemplate.executeWithoutResult(tr -> {
            outboxRepository.markAsProcessed(ids);
            log.debug("Marking {} messages as processed {}", ids.size(), ids);
        });
    }

}






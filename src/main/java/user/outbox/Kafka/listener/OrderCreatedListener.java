package user.outbox.Kafka.listener;

import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.errors.AuthorizationException;
import org.apache.kafka.common.errors.InvalidTopicException;
import org.apache.kafka.common.errors.RetriableException;
import org.apache.kafka.common.errors.SerializationException;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import user.outbox.model.ProcessedEvent;
import user.outbox.repository.ProcessedEventRepository;

import java.time.Instant;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class OrderCreatedListener {

    private final PaymentService paymentService;
    private final ProcessedEventRepository processedEventRepository;
    private final TransactionTemplate transactionTemplate;

    @RetryableTopic(attempts = "4",
            backOff = @BackOff(maxDelay = 2,
                    delay = 1000,
                    jitterString = "0.5"),
            exclude = {ValidationException.class, InvalidTopicException.class,
                    SerializationException.class, AuthorizationException.class},
            include = {RetriableException.class},
            dltStrategy = DltStrategy.FAIL_ON_ERROR)

    @KafkaListener(topics = "order-created", groupId = "payment")
    public void handle(String payload,
                       @Header("event-id")
                       String evntId,
                       @Header("aggregated-id")
                       String aggregatedID
            , Acknowledgment ack) {

        UUID eventId = UUID.fromString(evntId);
        UUID aggregatedId = UUID.fromString(aggregatedID);

        transactionTemplate.executeWithoutResult(action -> {
            if (processedEventRepository.existsByEventId(eventId)) {
                return;
            }
            paymentService.processPayment(aggregatedId);
            processedEventRepository.save(new ProcessedEvent(eventId));
        });
        ack.acknowledge();
    }

    @DltHandler
    public void handleDlt(String payload, @Header("event-id")String event){
        UUID eventId = UUID.fromString(event);

        DltEvent dltEvent = new DltEvent(
                eventId,
                "order-created",
                payload,
                Instant.now(),
                "Faild after retry"
        );

        DltEventRepository.save(dltEvent);
        log.error("Saved DLT event{} ", eventId);
    }
}



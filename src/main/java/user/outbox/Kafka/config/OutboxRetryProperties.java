package user.outbox.Kafka.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;


@ConfigurationProperties(prefix = "outbox.retry")
@Data
public class OutboxRetryProperties {
    private final Duration delay = Duration.ofMillis(50);
    private final Integer maxRetries = 2;
    private final Duration maxDelay = Duration.ofMillis(2);
    private final Double multiplier = 2.0;
    private final Duration  jitter = Duration.ofMillis(50);
}

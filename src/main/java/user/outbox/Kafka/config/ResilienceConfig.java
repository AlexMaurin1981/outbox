package user.outbox.Kafka.config;


import io.github.resilience4j.core.IntervalFunction;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import user.outbox.Kafka.config.OutboxRetryProperties;

@Configuration
@EnableConfigurationProperties(value = OutboxRetryProperties.class)
public class ResilienceConfig {

    public Retry outboxRetry(OutboxRetryProperties prop) {
        return Retry.of("outboxKafkaRetry", RetryConfig.custom()
                .maxAttempts(prop.getMaxRetries()).intervalFunction(IntervalFunction.ofExponentialRandomBackoff(
                        prop.getDelay(),
                        prop.getMultiplier(),
                        0.5,
                        prop.getMaxDelay()
                )).build());

    }
}

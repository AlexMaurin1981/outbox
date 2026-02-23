package user.outbox.Kafka.retryBudget;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Component
public class RetryBudget {

    private final AtomicLong successCount = new AtomicLong(0);
    private final AtomicLong failureCount = new AtomicLong(0);

    @Value("${budget.ratio:0.1}")
    private double retryRatio;

    public void recordSuccess() {
        successCount.incrementAndGet();
    }

    public boolean canRetry() {
        long success = successCount.get();
        long failure = failureCount.get();

        long budget = (long) (retryRatio * success);

        return failure < budget;

    }

    public void recordFailure() {
        failureCount.incrementAndGet();
    }


}

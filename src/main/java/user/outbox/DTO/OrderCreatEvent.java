package user.outbox.DTO;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderCreatEvent(@NotNull UUID orderId, @NotNull UUID userId, @NotNull @Positive BigDecimal amount) {



    }


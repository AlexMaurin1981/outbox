package user.outbox.model.factory;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import user.outbox.DTO.OrderCreatEvent;
import user.outbox.DTO.OrderMapper;
import user.outbox.model.Order;
import user.outbox.model.Outbox;

@Component
@Slf4j
@RequiredArgsConstructor
public class OutboxFactory {
private final OrderMapper orderMapper;
private final ObjectMapper objectMapper;

    public Outbox createForOrder(Order order) {
        log.debug("Creating Outbox from order ");
       try {
           OrderCreatEvent dto = orderMapper.toDto(order);

           String payload = objectMapper.writeValueAsString(dto);
           return Outbox.builder()
                   .aggregateId(order.getId())
                   .aggregatedType("Order")
                   .eventType("ORDER_CREATED")
                   .payload(payload)
                   .build();

       }catch (JacksonException e) {
           log.error("Failed to serialize order event for orderId={}", order.getId(), e);
           throw new OrderEventCreationException ("Event serialization failed",e);
       }
    }
}
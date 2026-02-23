package user.outbox.model.factory;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import user.outbox.model.Order;
import user.outbox.model.OrderStatus;

import java.time.Instant;

@Component
@Slf4j
public class OrderFactory {
    public Order creatFromCommand(CreateOrderCommand command){
        log.debug("Creating order from command for user: {}", command.userId());
        Order order = new Order();
        order.setUserId(command.userId());
        order.setAmount(command.amount());
        order.setStatus(OrderStatus.CREATED);
        order.setCreatedAt(Instant.now());

        log.debug("Order created");
        return order;
    }
}

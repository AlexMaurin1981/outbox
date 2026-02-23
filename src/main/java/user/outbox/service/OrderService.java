package user.outbox.service;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import user.outbox.model.Outbox;
import user.outbox.model.Order;
import user.outbox.model.factory.OrderFactory;
import user.outbox.model.factory.OutboxFactory;
import user.outbox.model.OrderStatus;
import user.outbox.repository.OutboxRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final OutboxFactory outboxFactory;
    private final OutboxRepository outboxRepository;
    private final OrderFactory orderFactory;
    @Transactional
    public OrderCreatedRespons createOrder(CreateOrderCommand command) {
        log.info("Creating order for User : {}", command.userid());
        Order order = orderFactory.creatFromCommand(command);


        orderRepository.save(order);
        log.info("Order {} saved with status: {}", order.getId(), order.getStatus());

        Outbox outbox = outboxFactory.createForOrder(order);
        outboxRepository.save(outbox);
        log.info("Outbox created for order {}", order.getId());

        log.info("Order {} marked as EVENT_PENDING", order.getId());
        order.setStatus(OrderStatus.EVENT_PENDING);

        return new OrderCreatedRespons(order.getId(), order.getStatus());
    }
}



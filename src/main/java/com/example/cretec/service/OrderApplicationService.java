package com.example.cretec.service;

import com.example.cretec.command.CreateOrderCommand;
import com.example.cretec.entity.Order;
import com.example.cretec.entity.OrderItem;
import com.example.cretec.infra.OrderEventPublisher;
import com.example.cretec.repository.OrderRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderApplicationService {

    private final OrderRepository orderRepository;
    private final OrderEventPublisher orderEventPublisher;

    public OrderApplicationService(
        OrderRepository orderRepository,
        OrderEventPublisher orderEventPublisher
    ) {
        this.orderRepository = orderRepository;
        this.orderEventPublisher = orderEventPublisher;
    }

    @Transactional
    public Long createOrder(CreateOrderCommand command, String traceId) {

        List<OrderItem> items = command.items().stream()
            .map(i -> OrderItem.create(
                i.productId(),
                i.quantity(),
                i.unitPrice()
            ))
            .toList();

        Order order = Order.create(command.customerId(), items);

        Order savedOrder = orderRepository.save(order);

        savedOrder.markInventoryRequested();

        orderEventPublisher.publishOrderCreated(savedOrder, traceId);

        return savedOrder.getId();
    }
}

package com.example.cretec.infra;

import com.example.cretec.entity.Order;
import com.example.cretec.event.OrderCreatedEvent;
import com.example.cretec.event.OrderCreatedItem;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderEventPublisher {

    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;
    private final String orderCreatedTopic;

    public OrderEventPublisher(
        @Qualifier("orderCreatedKafkaTemplate")
        KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate,
        @Value("${app.kafka.topics.order-created:order-created}") String orderCreatedTopic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.orderCreatedTopic = orderCreatedTopic;
    }

    public void publishOrderCreated(Order order, String traceId) {
        OrderCreatedEvent event = new OrderCreatedEvent(
            UUID.randomUUID().toString(),
            "OrderCreated",
            traceId,
            LocalDateTime.now(),
            order.getId(),
            order.getCustomerId(),
            order.getItems().stream()
                .map(item -> new OrderCreatedItem(
                    item.getProductId(),
                    item.getQuantity()
                ))
                .toList()
        );

        kafkaTemplate.send(
            orderCreatedTopic,
            String.valueOf(order.getId()),
            event
        );
    }
}

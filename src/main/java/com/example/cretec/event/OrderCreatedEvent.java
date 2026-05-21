package com.example.cretec.event;

import java.time.LocalDateTime;
import java.util.List;

public record OrderCreatedEvent(
    String eventId,
    String eventType,
    String traceId,
    LocalDateTime occurredAt,
    Long orderId,
    Long customerId,
    List<OrderCreatedItem> items
) {
}

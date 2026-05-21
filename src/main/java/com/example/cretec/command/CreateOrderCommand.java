package com.example.cretec.command;

import java.util.List;

public record CreateOrderCommand(
    Long customerId,
    List<CreateOrderItemCommand> items
) {
}
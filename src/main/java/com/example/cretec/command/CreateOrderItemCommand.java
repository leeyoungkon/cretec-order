package com.example.cretec.command;

import java.math.BigDecimal;

public record CreateOrderItemCommand(
    Long productId,
    int quantity,
    BigDecimal unitPrice
) {
}

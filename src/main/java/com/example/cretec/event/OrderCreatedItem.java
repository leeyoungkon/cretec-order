package com.example.cretec.event;

public record OrderCreatedItem(
    Long productId,
    int quantity
) {
}

package com.example.cretec.contoller;

import com.example.cretec.command.CreateOrderCommand;
import com.example.cretec.command.CreateOrderItemCommand;
import com.example.cretec.service.OrderApplicationService;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderApplicationService orderApplicationService;

    public OrderController(OrderApplicationService orderApplicationService) {
        this.orderApplicationService = orderApplicationService;
    }

    @PostMapping
    public ResponseEntity<CreateOrderResponse> createOrder(
        @RequestBody CreateOrderRequest request
    ) {
        String traceId = UUID.randomUUID().toString();

        CreateOrderCommand command = new CreateOrderCommand(
            request.customerId(),
            request.items().stream()
                .map(item -> new CreateOrderItemCommand(
                    item.productId(),
                    item.quantity(),
                    item.unitPrice()
                ))
                .toList()
        );

        Long orderId = orderApplicationService.createOrder(command, traceId);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(new CreateOrderResponse(orderId, traceId));
    }

    @ExceptionHandler({ IllegalArgumentException.class, IllegalStateException.class })
    public ResponseEntity<ErrorResponse> handleBusinessException(RuntimeException e) {
        return ResponseEntity
            .badRequest()
            .body(new ErrorResponse(e.getMessage()));
    }

    public record CreateOrderRequest(Long customerId, List<CreateOrderItemRequest> items) {
    }

    public record CreateOrderItemRequest(Long productId, int quantity, BigDecimal unitPrice) {
    }

    public record CreateOrderResponse(Long orderId, String traceId) {
    }

    public record ErrorResponse(String message) {
    }
}
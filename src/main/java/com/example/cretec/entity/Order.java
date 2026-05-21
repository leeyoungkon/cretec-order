package com.example.cretec.entity;

import com.example.cretec.domain.OrderStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @Version
    private Long version;

    @OneToMany(
        mappedBy = "order",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<OrderItem> items = new ArrayList<>();

    protected Order() {
    }

    private Order(Long customerId, List<OrderItem> items) {
        if (customerId == null) {
            throw new IllegalArgumentException("고객 ID는 필수입니다.");
        }

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("주문 상품은 최소 1개 이상이어야 합니다.");
        }

        this.customerId = customerId;
        this.status = OrderStatus.CREATED;

        for (OrderItem item : items) {
            addItem(item);
        }
    }

    public static Order create(Long customerId, List<OrderItem> items) {
        return new Order(customerId, items);
    }

    private void addItem(OrderItem item) {
        item.assignOrder(this);
        this.items.add(item);
    }

    public void markInventoryRequested() {
        if (this.status != OrderStatus.CREATED) {
            throw new IllegalStateException("재고 요청은 CREATED 상태에서만 가능합니다.");
        }
        this.status = OrderStatus.INVENTORY_REQUESTED;
    }

    public void markInventoryDeducted() {
        if (this.status != OrderStatus.INVENTORY_REQUESTED) {
            throw new IllegalStateException("재고 차감 완료 처리가 불가능한 상태입니다.");
        }
        this.status = OrderStatus.INVENTORY_DEDUCTED;
    }

    public void markInventoryFailed() {
        if (this.status != OrderStatus.INVENTORY_REQUESTED) {
            throw new IllegalStateException("재고 실패 처리가 불가능한 상태입니다.");
        }
        this.status = OrderStatus.INVENTORY_FAILED;
    }

    public void cancel() {
        if (this.status == OrderStatus.INVENTORY_DEDUCTED) {
            throw new IllegalStateException("이미 재고가 차감된 주문은 단순 취소할 수 없습니다.");
        }
        this.status = OrderStatus.CANCELED;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public OrderStatus getStatus() {
        return status;
    }
}

package com.example.demoagentgenerator.domain.model;

import com.example.demoagentgenerator.domain.exception.InvalidOrderStateException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Aggregate root for order lifecycle.
 * Invariants: at least one item; totalAmount = sum(line totals); PAID only if total >= 10 USD;
 * CANCELLED only if PENDING or PAID; SHIPPED only if PAID.
 */
public final class Order {

    private static final BigDecimal MINIMUM_ORDER_AMOUNT = new BigDecimal("10.00");

    private final UUID id;
    private final UUID customerId;
    private final List<OrderItem> items;
    private final LocalDateTime createdAt;

    private OrderStatus status;

    public Order(UUID id, UUID customerId, List<OrderItem> items, LocalDateTime createdAt) {
        if (id == null) {
            throw new IllegalArgumentException("Order id cannot be null");
        }
        if (customerId == null) {
            throw new IllegalArgumentException("Customer id cannot be null");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order must have at least one item");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("CreatedAt cannot be null");
        }
        this.id = id;
        this.customerId = customerId;
        this.items = new ArrayList<>(items);
        this.createdAt = createdAt;
        this.status = OrderStatus.PENDING;
    }

    public UUID getId() {
        return id;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public OrderStatus getStatus() {
        return status;
    }

    /**
     * Total amount = sum of (unitPrice * quantity) for all items.
     */
    public Money getTotalAmount() {
        return items.stream()
                .map(OrderItem::getLineTotal)
                .reduce(Money::add)
                .orElseThrow(() -> new IllegalStateException("Order must have at least one item"));
    }

    private boolean isPending() {
        return status == OrderStatus.PENDING;
    }

    private boolean canBeCancelled() {
        return status == OrderStatus.PENDING || status == OrderStatus.PAID;
    }

    private boolean meetsMinimumOrderAmount(Money total) {
        return total.getAmount().compareTo(MINIMUM_ORDER_AMOUNT) >= 0;
    }

    /**
     * Mark order as paid. Allowed only when total >= 10.00 USD.
     */
    public void markAsPaid() {
        if (!isPending()) {
            throw new InvalidOrderStateException("Order can only be marked as paid when PENDING");
        }
        Money total = getTotalAmount();
        if (!meetsMinimumOrderAmount(total)) {
            throw new InvalidOrderStateException(
                    "Order total must be at least 10.00 " + total.getCurrency() + " to be placed");
        }
        this.status = OrderStatus.PAID;
    }

    /**
     * Cancel order. Allowed only when PENDING or PAID.
     */
    public void cancel() {
        if (!canBeCancelled()) {
            throw new InvalidOrderStateException(
                    "Order can only be cancelled when PENDING or PAID, current: " + status);
        }
        this.status = OrderStatus.CANCELLED;
    }

    private boolean canBeShipped() {
        return status == OrderStatus.PAID;
    }

    /**
     * Mark order as shipped. Allowed only when PAID.
     */
    public void ship() {
        if (!canBeShipped()) {
            throw new InvalidOrderStateException(
                    "Order can only be shipped when PAID, current: " + status);
        }
        this.status = OrderStatus.SHIPPED;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return Objects.equals(id, order.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

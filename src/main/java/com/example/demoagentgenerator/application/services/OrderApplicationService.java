package com.example.demoagentgenerator.application.services;

import com.example.demoagentgenerator.application.ports.out.OrderRepository;
import com.example.demoagentgenerator.domain.model.Money;
import com.example.demoagentgenerator.domain.model.Order;
import com.example.demoagentgenerator.domain.model.OrderItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

/**
 * Application service that orchestrates order use cases.
 * Depends only on output ports (OrderRepository); used by input adapters (REST).
 */
@Service
public class OrderApplicationService {

    private final OrderRepository orderRepository;

    public OrderApplicationService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * Creates a new order and persists it.
     */
    public Order createOrder(UUID customerId, List<OrderItemDto> items) {
        List<OrderItem> domainItems = items.stream()
                .map(dto -> new OrderItem(
                        dto.getProductId(),
                        dto.getQuantity(),
                        new Money(dto.getUnitPriceAmount(), dto.getUnitPriceCurrency() != null ? dto.getUnitPriceCurrency() : "USD")))
                .collect(Collectors.toList());
        Order order = new Order(UUID.randomUUID(), customerId, domainItems, LocalDateTime.now());
        return orderRepository.save(order);
    }

    public Order getOrder(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
    }

    public Order markOrderAsPaid(UUID orderId) {
        Order order = getOrder(orderId);
        order.markAsPaid();
        return orderRepository.save(order);
    }

    public Order cancelOrder(UUID orderId) {
        Order order = getOrder(orderId);
        order.cancel();
        return orderRepository.save(order);
    }

    public Order shipOrder(UUID orderId) {
        Order order = getOrder(orderId);
        order.ship();
        return orderRepository.save(order);
    }

    /**
     * DTO for creating order items from the adapter layer.
     */
    public static final class OrderItemDto {
        private UUID productId;
        private int quantity;
        private BigDecimal unitPriceAmount;
        private String unitPriceCurrency;

        public UUID getProductId() { return productId; }
        public void setProductId(UUID productId) { this.productId = productId; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        public BigDecimal getUnitPriceAmount() { return unitPriceAmount; }
        public void setUnitPriceAmount(BigDecimal unitPriceAmount) { this.unitPriceAmount = unitPriceAmount; }
        public String getUnitPriceCurrency() { return unitPriceCurrency; }
        public void setUnitPriceCurrency(String unitPriceCurrency) { this.unitPriceCurrency = unitPriceCurrency; }
    }
}

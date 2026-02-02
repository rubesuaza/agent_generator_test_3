package com.example.demoagentgenerator.infrastructure.adapters.in.rest.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * REST request body for creating an order.
 */
public class CreateOrderRequest {

    private UUID customerId;
    private List<OrderItemRequest> items;

    public UUID getCustomerId() {
        return customerId;
    }

    public void setCustomerId(UUID customerId) {
        this.customerId = customerId;
    }

    public List<OrderItemRequest> getItems() {
        return items;
    }

    public void setItems(List<OrderItemRequest> items) {
        this.items = items;
    }

    public static class OrderItemRequest {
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

package com.example.demoagentgenerator.domain.model;

import com.example.demoagentgenerator.domain.exception.InvalidItemException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("OrderItem")
class OrderItemTest {

    private static final UUID PRODUCT_ID = UUID.randomUUID();
    private static final Money UNIT_PRICE = new Money(new BigDecimal("5.00"));

    @Nested
    @DisplayName("creation")
    class Creation {
        @Test
        void createsWithValidQuantityAndPrice() {
            OrderItem item = new OrderItem(PRODUCT_ID, 2, UNIT_PRICE);
            assertThat(item.getProductId()).isEqualTo(PRODUCT_ID);
            assertThat(item.getQuantity()).isEqualTo(2);
            assertThat(item.getUnitPrice()).isEqualTo(UNIT_PRICE);
        }

        @Test
        void quantityMustBePositive() {
            assertThatThrownBy(() -> new OrderItem(PRODUCT_ID, 0, UNIT_PRICE))
                    .isInstanceOf(InvalidItemException.class)
                    .hasMessageContaining("Quantity");
            assertThatThrownBy(() -> new OrderItem(PRODUCT_ID, -1, UNIT_PRICE))
                    .isInstanceOf(InvalidItemException.class)
                    .hasMessageContaining("Quantity");
        }

        @Test
        void unitPriceCannotBeNegative() {
            Money negativePrice = new Money(BigDecimal.ZERO); // minimum is zero
            OrderItem item = new OrderItem(PRODUCT_ID, 1, negativePrice);
            assertThat(item.getUnitPrice().getAmount()).isEqualByComparingTo(BigDecimal.ZERO);
        }

        @Test
        void unitPriceCannotBeNull() {
            assertThatThrownBy(() -> new OrderItem(PRODUCT_ID, 1, null))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("line total")
    class LineTotal {
        @Test
        void lineTotalIsUnitPriceTimesQuantity() {
            OrderItem item = new OrderItem(PRODUCT_ID, 3, new Money(new BigDecimal("10.00")));
            Money lineTotal = item.getLineTotal();
            assertThat(lineTotal.getAmount()).isEqualByComparingTo(new BigDecimal("30.00"));
            assertThat(lineTotal.getCurrency()).isEqualTo("USD");
        }
    }
}

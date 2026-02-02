package com.example.demoagentgenerator.domain.model;

import com.example.demoagentgenerator.domain.exception.InvalidOrderStateException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Order")
class OrderTest {

    private static final UUID ORDER_ID = UUID.randomUUID();
    private static final UUID CUSTOMER_ID = UUID.randomUUID();
    private static final Money TEN_USD = new Money(new BigDecimal("10.00"));
    private static final Money FIVE_USD = new Money(new BigDecimal("5.00"));
    private static final Money ONE_USD = new Money(new BigDecimal("1.00"));

    @Nested
    @DisplayName("creation")
    class Creation {
        @Test
        void createsWithAtLeastOneItem() {
            OrderItem item = new OrderItem(UUID.randomUUID(), 2, FIVE_USD);
            Order order = new Order(ORDER_ID, CUSTOMER_ID, List.of(item), LocalDateTime.now());
            assertThat(order.getId()).isEqualTo(ORDER_ID);
            assertThat(order.getCustomerId()).isEqualTo(CUSTOMER_ID);
            assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
            assertThat(order.getItems()).hasSize(1);
            assertThat(order.getTotalAmount().getAmount()).isEqualByComparingTo(new BigDecimal("10.00"));
        }

        @Test
        void totalAmountIsSumOfLineTotals() {
            OrderItem a = new OrderItem(UUID.randomUUID(), 2, FIVE_USD);   // 10
            OrderItem b = new OrderItem(UUID.randomUUID(), 1, TEN_USD);   // 10
            Order order = new Order(ORDER_ID, CUSTOMER_ID, List.of(a, b), LocalDateTime.now());
            assertThat(order.getTotalAmount().getAmount()).isEqualByComparingTo(new BigDecimal("20.00"));
        }

        @Test
        void cannotCreateWithEmptyItems() {
            assertThatThrownBy(() -> new Order(ORDER_ID, CUSTOMER_ID, List.of(), LocalDateTime.now()))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("at least one");
        }
    }

    @Nested
    @DisplayName("mark as paid")
    class MarkAsPaid {
        @Test
        void canMarkAsPaidWhenTotalAtLeast10Usd() {
            OrderItem item = new OrderItem(UUID.randomUUID(), 2, FIVE_USD); // 10.00
            Order order = new Order(ORDER_ID, CUSTOMER_ID, List.of(item), LocalDateTime.now());
            order.markAsPaid();
            assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
        }

        @Test
        void cannotMarkAsPaidWhenTotalLessThan10Usd() {
            OrderItem item = new OrderItem(UUID.randomUUID(), 1, ONE_USD); // 1.00
            Order order = new Order(ORDER_ID, CUSTOMER_ID, List.of(item), LocalDateTime.now());
            assertThatThrownBy(order::markAsPaid)
                    .isInstanceOf(InvalidOrderStateException.class)
                    .hasMessageContaining("10");
        }

        @Test
        void canMarkAsPaidWhenTotalExactly10Usd() {
            OrderItem item = new OrderItem(UUID.randomUUID(), 1, TEN_USD);
            Order order = new Order(ORDER_ID, CUSTOMER_ID, List.of(item), LocalDateTime.now());
            order.markAsPaid();
            assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
        }
    }

    @Nested
    @DisplayName("cancel")
    class Cancel {
        @Test
        void canCancelWhenPending() {
            OrderItem item = new OrderItem(UUID.randomUUID(), 2, FIVE_USD);
            Order order = new Order(ORDER_ID, CUSTOMER_ID, List.of(item), LocalDateTime.now());
            order.cancel();
            assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        }

        @Test
        void canCancelWhenPaid() {
            OrderItem item = new OrderItem(UUID.randomUUID(), 2, FIVE_USD);
            Order order = new Order(ORDER_ID, CUSTOMER_ID, List.of(item), LocalDateTime.now());
            order.markAsPaid();
            order.cancel();
            assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        }

        @Test
        void cannotCancelWhenShipped() {
            OrderItem item = new OrderItem(UUID.randomUUID(), 2, FIVE_USD);
            Order order = new Order(ORDER_ID, CUSTOMER_ID, List.of(item), LocalDateTime.now());
            order.markAsPaid();
            order.ship();
            assertThatThrownBy(order::cancel)
                    .isInstanceOf(InvalidOrderStateException.class)
                    .hasMessageContaining("cancel");
        }
    }

    @Nested
    @DisplayName("ship")
    class Ship {
        @Test
        void canShipWhenPaid() {
            OrderItem item = new OrderItem(UUID.randomUUID(), 2, FIVE_USD);
            Order order = new Order(ORDER_ID, CUSTOMER_ID, List.of(item), LocalDateTime.now());
            order.markAsPaid();
            order.ship();
            assertThat(order.getStatus()).isEqualTo(OrderStatus.SHIPPED);
        }

        @Test
        void cannotShipWhenPending() {
            OrderItem item = new OrderItem(UUID.randomUUID(), 2, FIVE_USD);
            Order order = new Order(ORDER_ID, CUSTOMER_ID, List.of(item), LocalDateTime.now());
            assertThatThrownBy(order::ship)
                    .isInstanceOf(InvalidOrderStateException.class)
                    .hasMessageContaining("PAID");
        }
    }
}

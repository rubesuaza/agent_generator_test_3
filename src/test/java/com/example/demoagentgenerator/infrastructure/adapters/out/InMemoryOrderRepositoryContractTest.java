package com.example.demoagentgenerator.infrastructure.adapters.out;

import com.example.demoagentgenerator.application.ports.out.OrderRepository;
import com.example.demoagentgenerator.domain.model.Money;
import com.example.demoagentgenerator.domain.model.Order;
import com.example.demoagentgenerator.domain.model.OrderItem;
import com.example.demoagentgenerator.domain.model.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contract tests for any OrderRepository implementation.
 * Ensures save/findById behavior expected by the application.
 */
@DisplayName("OrderRepository contract")
class InMemoryOrderRepositoryContractTest {

    private OrderRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryOrderRepository();
    }

    Order newOrder(UUID id, UUID customerId, List<OrderItem> items) {
        return new Order(id, customerId, items, LocalDateTime.now());
    }

    @Nested
    @DisplayName("save and findById")
    class SaveAndFind {
        @Test
        void saveReturnsSameOrder() {
            UUID id = UUID.randomUUID();
            UUID customerId = UUID.randomUUID();
            OrderItem item = new OrderItem(UUID.randomUUID(), 2, new Money(new BigDecimal("5.00")));
            Order order = newOrder(id, customerId, List.of(item));

            Order saved = repository.save(order);

            assertThat(saved).isNotNull();
            assertThat(saved.getId()).isEqualTo(id);
            assertThat(saved.getCustomerId()).isEqualTo(customerId);
            assertThat(saved.getStatus()).isEqualTo(OrderStatus.PENDING);
        }

        @Test
        void findByIdReturnsSavedOrder() {
            UUID id = UUID.randomUUID();
            UUID customerId = UUID.randomUUID();
            OrderItem item = new OrderItem(UUID.randomUUID(), 2, new Money(new BigDecimal("5.00")));
            Order order = newOrder(id, customerId, List.of(item));
            repository.save(order);

            Optional<Order> found = repository.findById(id);

            assertThat(found).isPresent();
            assertThat(found.get().getId()).isEqualTo(id);
            assertThat(found.get().getCustomerId()).isEqualTo(customerId);
            assertThat(found.get().getItems()).hasSize(1);
        }

        @Test
        void findByIdReturnsEmptyWhenNotPresent() {
            Optional<Order> found = repository.findById(UUID.randomUUID());
            assertThat(found).isEmpty();
        }

        @Test
        void saveOverwritesExistingOrderWithSameId() {
            UUID id = UUID.randomUUID();
            UUID customerId = UUID.randomUUID();
            OrderItem item = new OrderItem(UUID.randomUUID(), 1, new Money(new BigDecimal("10.00")));
            Order order = newOrder(id, customerId, List.of(item));
            repository.save(order);
            order.markAsPaid();
            repository.save(order);

            Optional<Order> found = repository.findById(id);
            assertThat(found).isPresent();
            assertThat(found.get().getStatus()).isEqualTo(OrderStatus.PAID);
        }
    }
}

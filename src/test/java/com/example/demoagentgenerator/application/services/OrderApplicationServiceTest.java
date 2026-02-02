package com.example.demoagentgenerator.application.services;

import com.example.demoagentgenerator.application.ports.out.OrderRepository;
import com.example.demoagentgenerator.domain.model.Order;
import com.example.demoagentgenerator.domain.model.OrderItem;
import com.example.demoagentgenerator.domain.model.OrderStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderApplicationService")
class OrderApplicationServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderApplicationService sut;

    private static final UUID CUSTOMER_ID = UUID.randomUUID();
    private static final UUID PRODUCT_ID = UUID.randomUUID();
    private static final UUID ORDER_ID = UUID.randomUUID();

    @Nested
    @DisplayName("createOrder")
    class CreateOrder {
        @Test
        void createsOrderAndPersistsViaRepository() {
            OrderApplicationService.OrderItemDto dto = new OrderApplicationService.OrderItemDto();
            dto.setProductId(PRODUCT_ID);
            dto.setQuantity(2);
            dto.setUnitPriceAmount(new BigDecimal("5.00"));
            dto.setUnitPriceCurrency("USD");

            Order savedOrder = createPendingOrder(ORDER_ID, CUSTOMER_ID);
            when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

            Order result = sut.createOrder(CUSTOMER_ID, List.of(dto));

            assertThat(result.getCustomerId()).isEqualTo(CUSTOMER_ID);
            assertThat(result.getStatus()).isEqualTo(OrderStatus.PENDING);
            assertThat(result.getItems()).hasSize(1);
            assertThat(result.getItems().get(0).getProductId()).isEqualTo(PRODUCT_ID);
            assertThat(result.getItems().get(0).getQuantity()).isEqualTo(2);
            assertThat(result.getItems().get(0).getUnitPrice().getAmount()).isEqualByComparingTo(new BigDecimal("5.00"));
            assertThat(result.getItems().get(0).getUnitPrice().getCurrency()).isEqualTo("USD");
            verify(orderRepository).save(result);
        }

        @Test
        void usesUsdWhenUnitPriceCurrencyIsNull() {
            OrderApplicationService.OrderItemDto dto = new OrderApplicationService.OrderItemDto();
            dto.setProductId(PRODUCT_ID);
            dto.setQuantity(1);
            dto.setUnitPriceAmount(new BigDecimal("10.00"));
            dto.setUnitPriceCurrency(null);

            when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

            Order result = sut.createOrder(CUSTOMER_ID, List.of(dto));

            assertThat(result.getItems().get(0).getUnitPrice().getCurrency()).isEqualTo("USD");
            verify(orderRepository).save(result);
        }

        @Test
        void mapsMultipleItemsCorrectly() {
            OrderApplicationService.OrderItemDto dto1 = new OrderApplicationService.OrderItemDto();
            dto1.setProductId(PRODUCT_ID);
            dto1.setQuantity(2);
            dto1.setUnitPriceAmount(new BigDecimal("5.00"));
            dto1.setUnitPriceCurrency("USD");
            OrderApplicationService.OrderItemDto dto2 = new OrderApplicationService.OrderItemDto();
            dto2.setProductId(UUID.randomUUID());
            dto2.setQuantity(1);
            dto2.setUnitPriceAmount(new BigDecimal("10.00"));
            dto2.setUnitPriceCurrency("EUR");

            when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

            Order result = sut.createOrder(CUSTOMER_ID, List.of(dto1, dto2));

            assertThat(result.getItems()).hasSize(2);
            assertThat(result.getItems().get(0).getUnitPrice().getCurrency()).isEqualTo("USD");
            assertThat(result.getItems().get(1).getUnitPrice().getCurrency()).isEqualTo("EUR");
            verify(orderRepository).save(result);
        }
    }

    @Nested
    @DisplayName("getOrder")
    class GetOrder {
        @Test
        void returnsOrderWhenFound() {
            Order order = createPendingOrder(ORDER_ID, CUSTOMER_ID);
            when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));

            Order result = sut.getOrder(ORDER_ID);

            assertThat(result).isSameAs(order);
            verify(orderRepository).findById(ORDER_ID);
        }

        @Test
        void throwsWhenOrderNotFound() {
            when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> sut.getOrder(ORDER_ID))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Order not found")
                    .hasMessageContaining(ORDER_ID.toString());
        }
    }

    @Nested
    @DisplayName("markOrderAsPaid")
    class MarkOrderAsPaid {
        @Test
        void loadsOrderMarksPaidAndSaves() {
            Order order = createPendingOrder(ORDER_ID, CUSTOMER_ID);
            when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));
            when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

            Order result = sut.markOrderAsPaid(ORDER_ID);

            assertThat(result.getStatus()).isEqualTo(OrderStatus.PAID);
            verify(orderRepository).findById(ORDER_ID);
            verify(orderRepository).save(order);
        }
    }

    @Nested
    @DisplayName("cancelOrder")
    class CancelOrder {
        @Test
        void loadsOrderCancelsAndSaves() {
            Order order = createPendingOrder(ORDER_ID, CUSTOMER_ID);
            when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));
            when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

            Order result = sut.cancelOrder(ORDER_ID);

            assertThat(result.getStatus()).isEqualTo(OrderStatus.CANCELLED);
            verify(orderRepository).findById(ORDER_ID);
            verify(orderRepository).save(order);
        }
    }

    @Nested
    @DisplayName("shipOrder")
    class ShipOrder {
        @Test
        void loadsOrderShipsAndSaves() {
            Order order = createPendingOrder(ORDER_ID, CUSTOMER_ID);
            order.markAsPaid();
            when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));
            when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

            Order result = sut.shipOrder(ORDER_ID);

            assertThat(result.getStatus()).isEqualTo(OrderStatus.SHIPPED);
            verify(orderRepository).findById(ORDER_ID);
            verify(orderRepository).save(order);
        }
    }

    private static Order createPendingOrder(UUID orderId, UUID customerId) {
        OrderItem item = new OrderItem(PRODUCT_ID, 2, new com.example.demoagentgenerator.domain.model.Money(new BigDecimal("5.00")));
        return new Order(orderId, customerId, List.of(item), LocalDateTime.now());
    }
}

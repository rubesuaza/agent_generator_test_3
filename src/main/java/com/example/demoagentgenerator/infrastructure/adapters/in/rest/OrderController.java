package com.example.demoagentgenerator.infrastructure.adapters.in.rest;

import com.example.demoagentgenerator.application.services.OrderApplicationService;
import com.example.demoagentgenerator.domain.exception.InvalidOrderStateException;
import com.example.demoagentgenerator.domain.model.Money;
import com.example.demoagentgenerator.domain.model.Order;
import com.example.demoagentgenerator.domain.model.OrderItem;
import com.example.demoagentgenerator.infrastructure.adapters.in.rest.dto.CreateOrderRequest;
import com.example.demoagentgenerator.infrastructure.adapters.in.rest.dto.OrderResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * REST input adapter for order operations.
 * Depends on OrderApplicationService (application layer); framework (Spring) only here.
 */
@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderApplicationService orderApplicationService;

    public OrderController(OrderApplicationService orderApplicationService) {
        this.orderApplicationService = orderApplicationService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody CreateOrderRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        List<OrderApplicationService.OrderItemDto> items = request.getItems().stream()
                .map(req -> {
                    OrderApplicationService.OrderItemDto dto = new OrderApplicationService.OrderItemDto();
                    dto.setProductId(req.getProductId());
                    dto.setQuantity(req.getQuantity());
                    dto.setUnitPriceAmount(req.getUnitPriceAmount());
                    dto.setUnitPriceCurrency(req.getUnitPriceCurrency());
                    return dto;
                })
                .collect(Collectors.toList());
        Order order = orderApplicationService.createOrder(request.getCustomerId(), items);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(order));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable UUID id) {
        Order order = orderApplicationService.getOrder(id);
        return ResponseEntity.ok(toResponse(order));
    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<OrderResponse> markAsPaid(@PathVariable UUID id) {
        Order order = orderApplicationService.markOrderAsPaid(id);
        return ResponseEntity.ok(toResponse(order));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancel(@PathVariable UUID id) {
        Order order = orderApplicationService.cancelOrder(id);
        return ResponseEntity.ok(toResponse(order));
    }

    @PostMapping("/{id}/ship")
    public ResponseEntity<OrderResponse> ship(@PathVariable UUID id) {
        Order order = orderApplicationService.shipOrder(id);
        return ResponseEntity.ok(toResponse(order));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Void> handleNotFound(IllegalArgumentException ex) {
        if (ex.getMessage() != null && ex.getMessage().contains("not found")) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.badRequest().build();
    }

    @ExceptionHandler({ InvalidOrderStateException.class, com.example.demoagentgenerator.domain.exception.InvalidItemException.class })
    public ResponseEntity<Void> handleDomainException(Exception ex) {
        return ResponseEntity.unprocessableEntity().build();
    }

    private static OrderResponse toResponse(Order order) {
        Money totalAmount = order.getTotalAmount();
        OrderResponse resp = new OrderResponse();
        resp.setId(order.getId());
        resp.setCustomerId(order.getCustomerId());
        resp.setTotalAmount(totalAmount.getAmount());
        resp.setCurrency(totalAmount.getCurrency());
        resp.setStatus(order.getStatus().name());
        resp.setCreatedAt(order.getCreatedAt());
        resp.setItems(order.getItems().stream().map(OrderController::toItemResponse).collect(Collectors.toList()));
        return resp;
    }

    private static OrderResponse.OrderItemResponse toItemResponse(OrderItem item) {
        OrderResponse.OrderItemResponse ir = new OrderResponse.OrderItemResponse();
        ir.setProductId(item.getProductId());
        ir.setQuantity(item.getQuantity());
        ir.setUnitPriceAmount(item.getUnitPrice().getAmount());
        ir.setUnitPriceCurrency(item.getUnitPrice().getCurrency());
        ir.setLineTotalAmount(item.getLineTotal().getAmount());
        return ir;
    }
}

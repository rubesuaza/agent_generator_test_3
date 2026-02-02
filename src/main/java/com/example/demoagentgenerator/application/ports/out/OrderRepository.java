package com.example.demoagentgenerator.application.ports.out;

import com.example.demoagentgenerator.domain.model.Order;

import java.util.Optional;
import java.util.UUID;

/**
 * Output port for order persistence.
 * Implemented by infrastructure adapters (e.g. InMemory, JPA).
 */
public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(UUID id);
}

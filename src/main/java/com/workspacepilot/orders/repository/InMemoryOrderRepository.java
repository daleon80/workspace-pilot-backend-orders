package com.workspacepilot.orders.repository;

import com.workspacepilot.orders.dto.OrderResponse;
import com.workspacepilot.orders.dto.OrderStatus;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** In-memory implementation used for the bootstrap phase. */
@Repository
public class InMemoryOrderRepository implements OrderRepository {

    private final ConcurrentMap<UUID, OrderResponse> store = new ConcurrentHashMap<>();

    @Override
    public List<OrderResponse> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(OrderResponse::createdAt))
                .toList();
    }

    @Override
    public List<OrderResponse> findByStatus(OrderStatus status) {
        return store.values().stream()
                .filter(order -> order.status() == status)
                .sorted(Comparator.comparing(OrderResponse::createdAt))
                .toList();
    }

    @Override
    public OrderResponse save(OrderResponse order) {
        store.put(order.id(), order);
        return order;
    }
}

package com.workspacepilot.orders.service;

import com.workspacepilot.orders.dto.CreateOrderRequest;
import com.workspacepilot.orders.dto.OrderResponse;
import com.workspacepilot.orders.dto.OrderStatus;
import com.workspacepilot.orders.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository repository;

    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }

    public List<OrderResponse> findAll() {
        return repository.findAll();
    }

    public List<OrderResponse> listOrders(OrderStatus status) {
        return status == null ? repository.findAll() : repository.findByStatus(status);
    }

    public OrderResponse create(CreateOrderRequest request) {
        OrderResponse order = new OrderResponse(
                UUID.randomUUID(),
                request.customerName().trim(),
                request.totalAmount().setScale(2, RoundingMode.HALF_UP),
                request.status() != null ? request.status() : OrderStatus.PENDING,
                Instant.now().truncatedTo(ChronoUnit.MILLIS));
        return repository.save(order);
    }
}

package com.workspacepilot.orders.repository;

import com.workspacepilot.orders.dto.OrderResponse;
import com.workspacepilot.orders.dto.OrderStatus;

import java.util.List;

public interface OrderRepository {

    List<OrderResponse> findAll();

    List<OrderResponse> findByStatus(OrderStatus status);

    OrderResponse save(OrderResponse order);
}

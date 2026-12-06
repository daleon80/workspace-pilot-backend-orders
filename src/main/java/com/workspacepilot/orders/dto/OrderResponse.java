package com.workspacepilot.orders.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Mirrors the Order schema in openapi.yaml. */
public record OrderResponse(
        UUID id,
        String customerName,
        BigDecimal totalAmount,
        OrderStatus status,
        Instant createdAt) {
}

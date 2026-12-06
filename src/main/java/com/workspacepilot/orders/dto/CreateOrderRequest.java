package com.workspacepilot.orders.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Mirrors the CreateOrderRequest schema in openapi.yaml. */
public record CreateOrderRequest(
        @NotBlank @Size(max = 120) String customerName,
        @NotNull @DecimalMin("0") BigDecimal totalAmount,
        OrderStatus status) {
}

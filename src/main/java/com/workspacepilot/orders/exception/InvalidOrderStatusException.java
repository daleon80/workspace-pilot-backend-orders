package com.workspacepilot.orders.exception;

/** Thrown when a status query parameter cannot be parsed to a valid OrderStatus. */
public class InvalidOrderStatusException extends RuntimeException {

    private final String value;

    public InvalidOrderStatusException(String value) {
        super("Invalid order status: " + value);
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}

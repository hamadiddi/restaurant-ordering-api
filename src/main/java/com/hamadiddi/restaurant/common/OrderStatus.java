package com.hamadiddi.restaurant.common;

public enum OrderStatus {
    PENDING_WAITER_CONFIRMATION,
    CONFIRMED_BY_WAITER,
    INVOICE_GENERATED,
    SENT_TO_KITCHEN,
    PREPARING,
    READY,
    SERVED,
    PAYMENT_PENDING,
    PAID,
    CANCELLED
}
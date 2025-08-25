package com.ecommerce.orderservice.model;

public enum OrderStatus {
    PENDING,                // just created, waiting for payment
    PAYMENT_AUTHORIZED,     // payment ok, waiting inventory
    INVENTORY_RESERVED,     // inventory ok, ready to confirm
    CONFIRMED,              // saga success, ready to ship
    CANCELLED,


    // for future use when ShippingMS is created
    PROCESSING,
    SHIPPED,
    DELIVERED
}
package com.example.demo.model;

public record ProductPrice(
        String productId,
        double price,
        String currency
) {
}

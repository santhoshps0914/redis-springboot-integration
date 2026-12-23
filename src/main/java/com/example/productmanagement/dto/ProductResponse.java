package com.example.productmanagement.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProductResponse(UUID id, String sku, String name, String description,
                              BigDecimal price, Integer quantity, String category,
                              Instant createdAt, Instant updatedAt) {}

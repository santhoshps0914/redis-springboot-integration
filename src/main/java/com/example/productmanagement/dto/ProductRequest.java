package com.example.productmanagement.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequest(
    @NotBlank @Size(max = 40) String sku,
    @NotBlank @Size(max = 150) String name,
    @Size(max = 2000) String description,
    @NotNull @DecimalMin(value = "0.01") @Digits(integer = 10, fraction = 2) BigDecimal price,
    @NotNull @Min(0) Integer quantity,
    @Size(max = 80) String category
) {}

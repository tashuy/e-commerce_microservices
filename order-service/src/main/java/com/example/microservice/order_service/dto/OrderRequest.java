package com.example.microservice.order_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record OrderRequest(
        @NotBlank String skuCode,
        @NotNull BigDecimal price,
        @NotNull Integer quantity,
        @NotNull @Valid UserDetails userDetails
) {
    public record UserDetails(
            @NotBlank String email,
            @NotBlank String firstName,
            @NotBlank String lastName
    ) {}
}

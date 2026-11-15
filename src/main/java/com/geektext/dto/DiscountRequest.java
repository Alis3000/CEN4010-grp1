package com.geektext.dto;


import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record DiscountRequest(
        @NotBlank(message = "publisher is required")
        String publisher,

        @NotNull(message = "discountPercent is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "discountPercent must be greater than 0")
        @DecimalMax(value = "100.0", message = "discountPercent must be at most 100")
        BigDecimal discountPercent
) { }

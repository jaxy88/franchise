package com.franchise.api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/** PATCH /api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock */
public record UpdateStockRequest(

        @Schema(description = "Nuevo stock del producto", example = "40")
        @NotNull(message = "El stock es obligatorio")
        @PositiveOrZero(message = "El stock no puede ser negativo")
        @Max(value = 1_000_000, message = "El stock no puede superar {value}")
        Integer stock
) {
}


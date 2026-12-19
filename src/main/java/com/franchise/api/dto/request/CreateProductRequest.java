package com.franchise.api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** POST /api/v1/franchises/{franchiseId}/branches/{branchId}/products */
public record CreateProductRequest(

        @Schema(description = "Nombre del producto", example = "Hamburguesa doble")
        @NotBlank(message = "El nombre del producto es obligatorio")
        @Size(max = 100, message = "El nombre del producto no puede superar {max} caracteres")
        String name,

        @Schema(description = "Cantidad inicial en stock", example = "25")
        @NotNull(message = "El stock es obligatorio")
        @PositiveOrZero(message = "El stock no puede ser negativo")
        @Max(value = 1_000_000, message = "El stock no puede superar {value}")
        Integer stock
) {
}

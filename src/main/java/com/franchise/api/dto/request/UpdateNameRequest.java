package com.franchise.api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Cambio de nombre. Se reutiliza en:
 *  PATCH /api/v1/franchises/{franchiseId}/name
 *  PATCH /api/v1/franchises/{franchiseId}/branches/{branchId}/name
 *  PATCH /api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/name
 */
public record UpdateNameRequest(

        @Schema(description = "Nuevo nombre", example = "Nuevo nombre")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar {max} caracteres")
        String name
) {
}

package com.franchise.api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** POST /api/v1/franchises/{franchiseId}/branches */
public record CreateBranchRequest(

        @Schema(description = "Nombre de la sucursal", example = "Sucursal Centro")
        @NotBlank(message = "El nombre de la sucursal es obligatorio")
        @Size(max = 100, message = "El nombre de la sucursal no puede superar {max} caracteres")
        String name
) {
}

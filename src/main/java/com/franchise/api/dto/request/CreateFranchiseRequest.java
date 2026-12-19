package com.franchise.api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** POST /api/v1/franchises */
public record CreateFranchiseRequest(

        @Schema(description = "Nombre de la franquicia", example = "Burger Planet")
        @NotBlank(message = "El nombre de la franquicia es obligatorio")
        @Size(max = 100, message = "El nombre de la franquicia no puede superar {max} caracteres")
        String name
) {
}


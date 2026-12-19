package com.franchise.api.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Sucursal: va embebida dentro de {@link Franchise}.
 * No es un @Document, así que su id lo genera la aplicación (UUID).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Branch {

    @Builder.Default
    private String id = UUID.randomUUID().toString();

    private String name;

    @Builder.Default
    private List<Product> products = new ArrayList<>();
}

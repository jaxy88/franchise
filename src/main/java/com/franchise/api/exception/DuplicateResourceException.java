package com.franchise.api.exception;


/** 409: ya existe un recurso con ese nombre (franquicia, sucursal o producto) */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }

    public static DuplicateResourceException franchise(String name) {
        return new DuplicateResourceException("Ya existe una franquicia con el nombre '" + name + "'");
    }

    public static DuplicateResourceException branch(String name) {
        return new DuplicateResourceException("Ya existe una sucursal con el nombre '" + name + "' en esta franquicia");
    }

    public static DuplicateResourceException product(String name) {
        return new DuplicateResourceException("Ya existe un producto con el nombre '" + name + "' en esta sucursal");
    }
}
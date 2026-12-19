package com.franchise.api.exception;


public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException franchise(String franchiseId) {
        return new ResourceNotFoundException("No existe la franquicia con id '" + franchiseId + "'");
    }

    public static ResourceNotFoundException branch(String branchId) {
        return new ResourceNotFoundException("No existe la sucursal con id '" + branchId + "' en esta franquicia");
    }

    public static ResourceNotFoundException product(String productId) {
        return new ResourceNotFoundException("No existe el producto con id '" + productId + "' en esta sucursal");
    }
}

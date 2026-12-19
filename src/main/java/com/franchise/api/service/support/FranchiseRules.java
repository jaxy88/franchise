package com.franchise.api.service.support;

import com.franchise.api.exception.DuplicateResourceException;
import com.franchise.api.exception.ResourceNotFoundException;
import com.franchise.api.model.Branch;
import com.franchise.api.model.Franchise;
import com.franchise.api.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;



/**
 * Reglas de navegación y validación dentro del documento de la franquicia.
 * Funciones puras (sin acceso a base de datos): fáciles de probar.
 */
public final class FranchiseRules {

    private FranchiseRules() {
    }

    /** Sucursales de la franquicia (nunca null) */
    public static List<Branch> branches(Franchise franchise) {
        if (franchise.getBranches() == null) {
            franchise.setBranches(new ArrayList<>());
        }
        return franchise.getBranches();
    }

    /** Productos de la sucursal (nunca null) */
    public static List<Product> products(Branch branch) {
        if (branch.getProducts() == null) {
            branch.setProducts(new ArrayList<>());
        }
        return branch.getProducts();
    }

    public static Branch findBranch(Franchise franchise, String branchId) {
        return branches(franchise).stream()
                .filter(b -> Objects.equals(b.getId(), branchId))
                .findFirst()
                .orElseThrow(() -> ResourceNotFoundException.branch(branchId));
    }

    public static Product findProduct(Branch branch, String productId) {
        return products(branch).stream()
                .filter(p -> Objects.equals(p.getId(), productId))
                .findFirst()
                .orElseThrow(() -> ResourceNotFoundException.product(productId));
    }

    /** Nombre de sucursal único dentro de la franquicia (excludeId: la que se está renombrando) */
    public static void ensureUniqueBranchName(Franchise franchise, String name, String excludeId) {
        boolean taken = branches(franchise).stream()
                .anyMatch(b -> !Objects.equals(b.getId(), excludeId) && b.getName().equalsIgnoreCase(name));
        if (taken) {
            throw DuplicateResourceException.branch(name);
        }
    }

    /** Nombre de producto único dentro de la sucursal (excludeId: el que se está renombrando) */
    public static void ensureUniqueProductName(Branch branch, String name, String excludeId) {
        boolean taken = products(branch).stream()
                .anyMatch(p -> !Objects.equals(p.getId(), excludeId) && p.getName().equalsIgnoreCase(name));
        if (taken) {
            throw DuplicateResourceException.product(name);
        }
    }
}

package com.franchise.api.support;

import java.util.ArrayList;
import java.util.List;

import com.franchise.api.model.Branch;
import com.franchise.api.model.Franchise;
import com.franchise.api.model.Product;

/** Datos de prueba con listas mutables (los servicios agregan y quitan elementos) */
public final class TestData {

    public static final String FRANCHISE_ID = "f-1";

    private TestData() {
    }

    public static Franchise franchise(String id, String name, Branch... branches) {
        return Franchise.builder()
                .id(id)
                .name(name)
                .version(0L)
                .branches(new ArrayList<>(List.of(branches)))
                .build();
    }

    public static Branch branch(String id, String name, Product... products) {
        return Branch.builder()
                .id(id)
                .name(name)
                .products(new ArrayList<>(List.of(products)))
                .build();
    }

    public static Product product(String id, String name, int stock) {
        return Product.builder()
                .id(id)
                .name(name)
                .stock(stock)
                .build();
    }
}

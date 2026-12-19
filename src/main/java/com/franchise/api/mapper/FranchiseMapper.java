package com.franchise.api.mapper;

import com.franchise.api.dto.request.CreateBranchRequest;
import com.franchise.api.dto.request.CreateFranchiseRequest;
import com.franchise.api.dto.request.CreateProductRequest;
import com.franchise.api.dto.response.BranchResponse;
import com.franchise.api.dto.response.FranchiseResponse;
import com.franchise.api.dto.response.ProductResponse;
import com.franchise.api.dto.response.TopStockProductResponse;
import com.franchise.api.model.Branch;
import com.franchise.api.model.Franchise;
import com.franchise.api.model.Product;

import java.util.List;

public final class FranchiseMapper {

    private FranchiseMapper() {
    }

    public static Franchise toFranchise(CreateFranchiseRequest request) {
        return Franchise.builder()
                .name(request.name().trim())
                .build();
    }

    public static Branch toBranch(CreateBranchRequest request) {
        return Branch.builder()
                .name(request.name().trim())
                .build();
    }

    public static Product toProduct(CreateProductRequest request) {
        return Product.builder()
                .name(request.name().trim())
                .stock(request.stock())
                .build();
    }


    public static ProductResponse toResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getStock());
    }

    public static BranchResponse toResponse(Branch branch) {
        List<ProductResponse> products = branch.getProducts() == null
                ? List.of()
                : branch.getProducts().stream().map(FranchiseMapper::toResponse).toList();
        return new BranchResponse(branch.getId(), branch.getName(), products);
    }

    public static FranchiseResponse toResponse(Franchise franchise) {
        List<BranchResponse> branches = franchise.getBranches() == null
                ? List.of()
                : franchise.getBranches().stream().map(FranchiseMapper::toResponse).toList();
        return new FranchiseResponse(
                franchise.getId(),
                franchise.getName(),
                branches,
                franchise.getCreatedAt(),
                franchise.getUpdatedAt());
    }

    public static TopStockProductResponse toTopStock(Branch branch, Product product) {
        return new TopStockProductResponse(
                branch.getId(),
                branch.getName(),
                product.getId(),
                product.getName(),
                product.getStock());
    }
}

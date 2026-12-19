package com.franchise.api.service.impl;



import java.util.Comparator;
import java.util.Objects;

import com.franchise.api.dto.request.CreateProductRequest;
import com.franchise.api.dto.request.UpdateNameRequest;
import com.franchise.api.dto.request.UpdateStockRequest;
import com.franchise.api.dto.response.ProductResponse;
import com.franchise.api.dto.response.TopStockProductResponse;
import com.franchise.api.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import com.franchise.api.mapper.FranchiseMapper;
import com.franchise.api.model.Branch;
import com.franchise.api.model.Product;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import com.franchise.api.service.ProductService;
import com.franchise.api.service.support.FranchiseUpdater;

import static com.franchise.api.service.support.FranchiseRules.*;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    /** Mayor stock; si empatan, gana el nombre alfabéticamente menor (resultado estable) */
    private static final Comparator<Product> BY_STOCK =
            Comparator.comparing((Product p) -> Objects.requireNonNullElse(p.getStock(), 0))
                    .thenComparing(Product::getName, Comparator.reverseOrder());

    private final FranchiseUpdater updater;

    @Override
    public Mono<ProductResponse> addProduct(String franchiseId, String branchId, CreateProductRequest request) {
        return updater.modify(franchiseId, franchise -> {
                    Branch branch = findBranch(franchise, branchId);
                    Product product = FranchiseMapper.toProduct(request);
                    ensureUniqueProductName(branch, product.getName(), null);
                    products(branch).add(product);
                    return product;
                })
                .map(FranchiseMapper::toResponse);
    }

    @Override
    public Mono<Void> deleteProduct(String franchiseId, String branchId, String productId) {
        return updater.modify(franchiseId, franchise -> {
                    Branch branch = findBranch(franchise, branchId);
                    boolean removed = products(branch).removeIf(p -> Objects.equals(p.getId(), productId));
                    if (!removed) {
                        throw ResourceNotFoundException.product(productId);
                    }
                    return Boolean.TRUE;
                })
                .then();
    }

    @Override
    public Mono<ProductResponse> updateStock(String franchiseId, String branchId, String productId,
                                             UpdateStockRequest request) {
        return updater.modify(franchiseId, franchise -> {
                    Product product = findProduct(findBranch(franchise, branchId), productId);
                    product.setStock(request.stock());
                    return product;
                })
                .map(FranchiseMapper::toResponse);
    }

    @Override
    public Mono<ProductResponse> updateName(String franchiseId, String branchId, String productId,
                                            UpdateNameRequest request) {
        String name = request.name().trim();
        return updater.modify(franchiseId, franchise -> {
                    Branch branch = findBranch(franchise, branchId);
                    Product product = findProduct(branch, productId);
                    ensureUniqueProductName(branch, name, productId);
                    product.setName(name);
                    return product;
                })
                .map(FranchiseMapper::toResponse);
    }

    @Override
    public Flux<TopStockProductResponse> findTopStockProducts(String franchiseId) {
        return updater.findOrFail(franchiseId)
                .flatMapMany(franchise -> Flux.fromIterable(branches(franchise)))
                // Sucursales sin productos no aparecen en el listado
                .concatMap(branch -> Mono.justOrEmpty(products(branch).stream().max(BY_STOCK))
                        .map(top -> FranchiseMapper.toTopStock(branch, top)));
    }
}


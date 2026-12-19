package com.franchise.api.service;


import com.franchise.api.dto.request.CreateProductRequest;
import com.franchise.api.dto.request.UpdateNameRequest;
import com.franchise.api.dto.request.UpdateStockRequest;
import com.franchise.api.dto.response.ProductResponse;
import com.franchise.api.dto.response.TopStockProductResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductService {

    Mono<ProductResponse> addProduct(String franchiseId, String branchId, CreateProductRequest request);

    Mono<Void> deleteProduct(String franchiseId, String branchId, String productId);

    Mono<ProductResponse> updateStock(String franchiseId, String branchId, String productId, UpdateStockRequest request);

    Mono<ProductResponse> updateName(String franchiseId, String branchId, String productId, UpdateNameRequest request);

    /** Por cada sucursal de la franquicia, el producto con más stock */
    Flux<TopStockProductResponse> findTopStockProducts(String franchiseId);
}

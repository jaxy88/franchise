package com.franchise.api.controller;

import com.franchise.api.dto.request.CreateProductRequest;
import com.franchise.api.dto.request.UpdateNameRequest;
import com.franchise.api.dto.request.UpdateStockRequest;
import com.franchise.api.dto.response.ProductResponse;
import com.franchise.api.dto.response.TopStockProductResponse;
import com.franchise.api.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Tag(name = "Productos")
@RestController
@RequestMapping("/api/v1/franchises/{franchiseId}")
@RequiredArgsConstructor
public class ProductController {

    private static final String PRODUCT_PATH = "/branches/{branchId}/products/{productId}";

    private final ProductService productService;

    @Operation(summary = "Agregar un producto a una sucursal")
    @PostMapping("/branches/{branchId}/products")
    public Mono<ResponseEntity<ProductResponse>> addProduct(@PathVariable String franchiseId,
                                                            @PathVariable String branchId,
                                                            @Valid @RequestBody CreateProductRequest request) {
        return productService.addProduct(franchiseId, branchId, request)
                .map(created -> ResponseEntity.status(HttpStatus.CREATED).body(created));
    }

    @Operation(summary = "Eliminar un producto de una sucursal")
    @DeleteMapping(PRODUCT_PATH)
    public Mono<ResponseEntity<Void>> deleteProduct(@PathVariable String franchiseId,
                                                    @PathVariable String branchId,
                                                    @PathVariable String productId) {
        return productService.deleteProduct(franchiseId, branchId, productId)
                .then(Mono.just(ResponseEntity.noContent().<Void>build()));
    }

    @Operation(summary = "Modificar el stock de un producto")
    @PatchMapping(PRODUCT_PATH + "/stock")
    public Mono<ResponseEntity<ProductResponse>> updateStock(@PathVariable String franchiseId,
                                                             @PathVariable String branchId,
                                                             @PathVariable String productId,
                                                             @Valid @RequestBody UpdateStockRequest request) {
        return productService.updateStock(franchiseId, branchId, productId, request).map(ResponseEntity::ok);
    }

    @Operation(summary = "Actualizar el nombre de un producto")
    @PatchMapping(PRODUCT_PATH + "/name")
    public Mono<ResponseEntity<ProductResponse>> updateName(@PathVariable String franchiseId,
                                                            @PathVariable String branchId,
                                                            @PathVariable String productId,
                                                            @Valid @RequestBody UpdateNameRequest request) {
        return productService.updateName(franchiseId, branchId, productId, request).map(ResponseEntity::ok);
    }

    @Operation(summary = "Producto con más stock de cada sucursal de la franquicia")
    @GetMapping("/top-stock-products")
    public Flux<TopStockProductResponse> findTopStockProducts(@PathVariable String franchiseId) {
        return productService.findTopStockProducts(franchiseId);
    }
}

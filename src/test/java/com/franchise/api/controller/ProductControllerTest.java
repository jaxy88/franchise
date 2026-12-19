package com.franchise.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.franchise.api.dto.request.CreateProductRequest;
import com.franchise.api.dto.request.UpdateNameRequest;
import com.franchise.api.dto.request.UpdateStockRequest;
import com.franchise.api.dto.response.ProductResponse;
import com.franchise.api.dto.response.TopStockProductResponse;
import com.franchise.api.exception.ResourceNotFoundException;
import com.franchise.api.service.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@WebFluxTest(controllers = ProductController.class)
class ProductControllerTest {

    private static final String BRANCH = "/api/v1/franchises/f-1/branches/b-1";
    private static final String PRODUCT = BRANCH + "/products/p-1";

    @Autowired
    private WebTestClient client;

    @MockitoBean
    private ProductService productService;

    @Test
    @DisplayName("POST agrega el producto: 201")
    void addProductReturns201() {
        when(productService.addProduct(eq("f-1"), eq("b-1"), any(CreateProductRequest.class)))
                .thenReturn(Mono.just(new ProductResponse("p-1", "Hamburguesa", 25)));

        client.post().uri(BRANCH + "/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new CreateProductRequest("Hamburguesa", 25))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo("p-1")
                .jsonPath("$.stock").isEqualTo(25);
    }

    @Test
    @DisplayName("POST con stock negativo: 400 y no llama al servicio")
    void addProductNegativeStockReturns400() {
        client.post().uri(BRANCH + "/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new CreateProductRequest("Hamburguesa", -5))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.details[0].field").isEqualTo("stock");

        verify(productService, never()).addProduct(any(), any(), any());
    }

    @Test
    @DisplayName("POST sin stock: 400")
    void addProductWithoutStockReturns400() {
        client.post().uri(BRANCH + "/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"name\":\"Hamburguesa\"}")
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("DELETE elimina el producto: 204")
    void deleteProductReturns204() {
        when(productService.deleteProduct("f-1", "b-1", "p-1")).thenReturn(Mono.empty());

        client.delete().uri(PRODUCT)
                .exchange()
                .expectStatus().isNoContent()
                .expectBody().isEmpty();
    }

    @Test
    @DisplayName("DELETE de un producto inexistente: 404")
    void deleteProductNotFound() {
        when(productService.deleteProduct("f-1", "b-1", "p-1"))
                .thenReturn(Mono.error(ResourceNotFoundException.product("p-1")));

        client.delete().uri(PRODUCT)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("PATCH /stock modifica el stock: 200")
    void updateStockReturns200() {
        when(productService.updateStock(eq("f-1"), eq("b-1"), eq("p-1"), any(UpdateStockRequest.class)))
                .thenReturn(Mono.just(new ProductResponse("p-1", "Hamburguesa", 80)));

        client.patch().uri(PRODUCT + "/stock")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new UpdateStockRequest(80))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.stock").isEqualTo(80);
    }

    @Test
    @DisplayName("PATCH /name actualiza el nombre del producto: 200")
    void updateNameReturns200() {
        when(productService.updateName(eq("f-1"), eq("b-1"), eq("p-1"), any(UpdateNameRequest.class)))
                .thenReturn(Mono.just(new ProductResponse("p-1", "Hamburguesa triple", 25)));

        client.patch().uri(PRODUCT + "/name")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new UpdateNameRequest("Hamburguesa triple"))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Hamburguesa triple");
    }

    @Test
    @DisplayName("GET top-stock-products: un producto por sucursal con su sucursal")
    void topStockReturnsList() {
        when(productService.findTopStockProducts("f-1")).thenReturn(Flux.just(
                new TopStockProductResponse("b-1", "Centro", "p-2", "Papas", 60),
                new TopStockProductResponse("b-2", "Norte", "p-3", "Malteada", 40)));

        client.get().uri("/api/v1/franchises/f-1/top-stock-products")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(2)
                .jsonPath("$[0].branchName").isEqualTo("Centro")
                .jsonPath("$[0].productName").isEqualTo("Papas")
                .jsonPath("$[1].stock").isEqualTo(40);
    }
}

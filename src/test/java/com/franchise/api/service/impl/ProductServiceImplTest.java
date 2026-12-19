package com.franchise.api.service.impl;

import static com.franchise.api.support.TestData.FRANCHISE_ID;
import static com.franchise.api.support.TestData.branch;
import static com.franchise.api.support.TestData.franchise;
import static com.franchise.api.support.TestData.product;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.franchise.api.dto.request.CreateProductRequest;
import com.franchise.api.dto.request.UpdateNameRequest;
import com.franchise.api.dto.request.UpdateStockRequest;
import com.franchise.api.dto.response.TopStockProductResponse;
import com.franchise.api.exception.DuplicateResourceException;
import com.franchise.api.exception.ResourceNotFoundException;
import com.franchise.api.model.Franchise;
import com.franchise.api.repository.FranchiseRepository;
import com.franchise.api.service.support.FranchiseUpdater;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private FranchiseRepository repository;

    private ProductServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ProductServiceImpl(new FranchiseUpdater(repository));
    }

    private void saveReturnsArgument() {
        when(repository.save(any(Franchise.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));
    }

    /** Franquicia con una sucursal "b-1" y dos productos */
    private Franchise sampleFranchise() {
        return franchise(FRANCHISE_ID, "Burger",
                branch("b-1", "Centro", product("p-1", "Hamburguesa", 25), product("p-2", "Papas", 60)));
    }

    @Test
    @DisplayName("Agrega un producto a la sucursal")
    void addsProduct() {
        when(repository.findById(FRANCHISE_ID)).thenReturn(Mono.just(sampleFranchise()));
        saveReturnsArgument();

        StepVerifier.create(service.addProduct(FRANCHISE_ID, "b-1", new CreateProductRequest(" Malteada ", 40)))
                .assertNext(response -> {
                    assertThat(response.id()).isNotBlank();
                    assertThat(response.name()).isEqualTo("Malteada");
                    assertThat(response.stock()).isEqualTo(40);
                })
                .verifyComplete();

        ArgumentCaptor<Franchise> saved = ArgumentCaptor.forClass(Franchise.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getBranches().get(0).getProducts()).hasSize(3);
    }

    @Test
    @DisplayName("No agrega un producto con nombre repetido en la sucursal → 409")
    void rejectsDuplicateProduct() {
        when(repository.findById(FRANCHISE_ID)).thenReturn(Mono.just(sampleFranchise()));

        StepVerifier.create(service.addProduct(FRANCHISE_ID, "b-1", new CreateProductRequest("PAPAS", 5)))
                .expectError(DuplicateResourceException.class)
                .verify();

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Agregar producto a una sucursal inexistente → 404")
    void addProductBranchNotFound() {
        when(repository.findById(FRANCHISE_ID)).thenReturn(Mono.just(sampleFranchise()));

        StepVerifier.create(service.addProduct(FRANCHISE_ID, "b-9", new CreateProductRequest("Malteada", 5)))
                .expectError(ResourceNotFoundException.class)
                .verify();
    }

    @Test
    @DisplayName("Elimina el producto de la sucursal")
    void deletesProduct() {
        when(repository.findById(FRANCHISE_ID)).thenReturn(Mono.just(sampleFranchise()));
        saveReturnsArgument();

        StepVerifier.create(service.deleteProduct(FRANCHISE_ID, "b-1", "p-2"))
                .verifyComplete();

        ArgumentCaptor<Franchise> saved = ArgumentCaptor.forClass(Franchise.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getBranches().get(0).getProducts())
                .extracting("id")
                .containsExactly("p-1");
    }

    @Test
    @DisplayName("Eliminar un producto inexistente → 404 y no guarda")
    void deleteProductNotFound() {
        when(repository.findById(FRANCHISE_ID)).thenReturn(Mono.just(sampleFranchise()));

        StepVerifier.create(service.deleteProduct(FRANCHISE_ID, "b-1", "p-9"))
                .expectError(ResourceNotFoundException.class)
                .verify();

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Modifica el stock del producto")
    void updatesStock() {
        when(repository.findById(FRANCHISE_ID)).thenReturn(Mono.just(sampleFranchise()));
        saveReturnsArgument();

        StepVerifier.create(service.updateStock(FRANCHISE_ID, "b-1", "p-1", new UpdateStockRequest(80)))
                .assertNext(response -> {
                    assertThat(response.id()).isEqualTo("p-1");
                    assertThat(response.stock()).isEqualTo(80);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Modificar stock de un producto inexistente → 404")
    void updateStockProductNotFound() {
        when(repository.findById(FRANCHISE_ID)).thenReturn(Mono.just(sampleFranchise()));

        StepVerifier.create(service.updateStock(FRANCHISE_ID, "b-1", "p-9", new UpdateStockRequest(10)))
                .expectError(ResourceNotFoundException.class)
                .verify();
    }

    @Test
    @DisplayName("Actualiza el nombre del producto")
    void updatesProductName() {
        when(repository.findById(FRANCHISE_ID)).thenReturn(Mono.just(sampleFranchise()));
        saveReturnsArgument();

        StepVerifier.create(service.updateName(FRANCHISE_ID, "b-1", "p-1", new UpdateNameRequest("Hamburguesa triple")))
                .assertNext(response -> assertThat(response.name()).isEqualTo("Hamburguesa triple"))
                .verifyComplete();
    }

    @Test
    @DisplayName("No renombra un producto con el nombre de otro de la misma sucursal → 409")
    void updateProductNameRejectsDuplicate() {
        when(repository.findById(FRANCHISE_ID)).thenReturn(Mono.just(sampleFranchise()));

        StepVerifier.create(service.updateName(FRANCHISE_ID, "b-1", "p-1", new UpdateNameRequest("Papas")))
                .expectError(DuplicateResourceException.class)
                .verify();
    }

    @Test
    @DisplayName("Top stock: un producto por sucursal, indicando la sucursal; omite sucursales vacías")
    void topStockPerBranch() {
        Franchise franchise = franchise(FRANCHISE_ID, "Burger",
                branch("b-1", "Centro", product("p-1", "Hamburguesa", 25), product("p-2", "Papas", 60)),
                branch("b-2", "Norte", product("p-3", "Malteada", 40)),
                branch("b-3", "Sur"));
        when(repository.findById(FRANCHISE_ID)).thenReturn(Mono.just(franchise));

        StepVerifier.create(service.findTopStockProducts(FRANCHISE_ID))
                .expectNext(new TopStockProductResponse("b-1", "Centro", "p-2", "Papas", 60))
                .expectNext(new TopStockProductResponse("b-2", "Norte", "p-3", "Malteada", 40))
                .verifyComplete();
    }

    @Test
    @DisplayName("Top stock: si dos productos empatan, gana el primero en orden alfabético")
    void topStockTieBreaksByName() {
        Franchise franchise = franchise(FRANCHISE_ID, "Burger",
                branch("b-1", "Centro", product("p-1", "Zanahoria", 30), product("p-2", "Arepa", 30)));
        when(repository.findById(FRANCHISE_ID)).thenReturn(Mono.just(franchise));

        StepVerifier.create(service.findTopStockProducts(FRANCHISE_ID))
                .assertNext(top -> assertThat(top.productName()).isEqualTo("Arepa"))
                .verifyComplete();
    }

    @Test
    @DisplayName("Top stock de una franquicia inexistente → 404")
    void topStockFranchiseNotFound() {
        when(repository.findById(FRANCHISE_ID)).thenReturn(Mono.empty());

        StepVerifier.create(service.findTopStockProducts(FRANCHISE_ID))
                .expectError(ResourceNotFoundException.class)
                .verify();
    }
}

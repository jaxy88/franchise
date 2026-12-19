package com.franchise.api.service.impl;

import static com.franchise.api.support.TestData.FRANCHISE_ID;
import static com.franchise.api.support.TestData.branch;
import static com.franchise.api.support.TestData.franchise;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.franchise.api.dto.request.CreateBranchRequest;
import com.franchise.api.dto.request.UpdateNameRequest;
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
class BranchServiceImplTest {

    @Mock
    private FranchiseRepository repository;

    private BranchServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new BranchServiceImpl(new FranchiseUpdater(repository));
    }

    private void saveReturnsArgument() {
        when(repository.save(any(Franchise.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));
    }

    @Test
    @DisplayName("Agrega la sucursal a la franquicia y la guarda")
    void addsBranch() {
        when(repository.findById(FRANCHISE_ID)).thenReturn(Mono.just(franchise(FRANCHISE_ID, "Burger")));
        saveReturnsArgument();

        StepVerifier.create(service.addBranch(FRANCHISE_ID, new CreateBranchRequest(" Sucursal Centro ")))
                .assertNext(response -> {
                    assertThat(response.id()).isNotBlank();
                    assertThat(response.name()).isEqualTo("Sucursal Centro");
                    assertThat(response.products()).isEmpty();
                })
                .verifyComplete();

        ArgumentCaptor<Franchise> saved = ArgumentCaptor.forClass(Franchise.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getBranches()).hasSize(1);
    }

    @Test
    @DisplayName("No agrega una sucursal con nombre repetido → 409")
    void rejectsDuplicateBranch() {
        when(repository.findById(FRANCHISE_ID))
                .thenReturn(Mono.just(franchise(FRANCHISE_ID, "Burger", branch("b-1", "Centro"))));

        StepVerifier.create(service.addBranch(FRANCHISE_ID, new CreateBranchRequest("centro")))
                .expectError(DuplicateResourceException.class)
                .verify();

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Agregar sucursal a una franquicia inexistente → 404")
    void addBranchFranchiseNotFound() {
        when(repository.findById(FRANCHISE_ID)).thenReturn(Mono.empty());

        StepVerifier.create(service.addBranch(FRANCHISE_ID, new CreateBranchRequest("Centro")))
                .expectError(ResourceNotFoundException.class)
                .verify();
    }

    @Test
    @DisplayName("Actualiza el nombre de la sucursal")
    void updatesBranchName() {
        when(repository.findById(FRANCHISE_ID))
                .thenReturn(Mono.just(franchise(FRANCHISE_ID, "Burger", branch("b-1", "Centro"))));
        saveReturnsArgument();

        StepVerifier.create(service.updateName(FRANCHISE_ID, "b-1", new UpdateNameRequest("Centro Histórico")))
                .assertNext(response -> {
                    assertThat(response.id()).isEqualTo("b-1");
                    assertThat(response.name()).isEqualTo("Centro Histórico");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Renombrar una sucursal inexistente → 404")
    void updateNameBranchNotFound() {
        when(repository.findById(FRANCHISE_ID)).thenReturn(Mono.just(franchise(FRANCHISE_ID, "Burger")));

        StepVerifier.create(service.updateName(FRANCHISE_ID, "b-9", new UpdateNameRequest("Otra")))
                .expectError(ResourceNotFoundException.class)
                .verify();

        verify(repository, never()).save(any());
    }
}

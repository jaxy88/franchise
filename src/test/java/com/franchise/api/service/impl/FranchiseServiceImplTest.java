package com.franchise.api.service.impl;

import static com.franchise.api.support.TestData.FRANCHISE_ID;
import static com.franchise.api.support.TestData.franchise;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.franchise.api.dto.request.CreateFranchiseRequest;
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
import org.springframework.dao.DuplicateKeyException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class FranchiseServiceImplTest {

    @Mock
    private FranchiseRepository repository;

    private FranchiseServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new FranchiseServiceImpl(repository, new FranchiseUpdater(repository));
    }

    @Test
    @DisplayName("Crea la franquicia con el nombre sin espacios sobrantes")
    void createsFranchise() {
        when(repository.existsByNameIgnoreCase("Burger Planet")).thenReturn(Mono.just(false));
        when(repository.save(any(Franchise.class))).thenAnswer(inv -> {
            Franchise f = inv.getArgument(0);
            f.setId(FRANCHISE_ID);
            return Mono.just(f);
        });

        StepVerifier.create(service.create(new CreateFranchiseRequest("  Burger Planet  ")))
                .assertNext(response -> {
                    assertThat(response.id()).isEqualTo(FRANCHISE_ID);
                    assertThat(response.name()).isEqualTo("Burger Planet");
                    assertThat(response.branches()).isEmpty();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("No crea la franquicia si el nombre ya existe → 409")
    void rejectsDuplicateName() {
        when(repository.existsByNameIgnoreCase("Burger")).thenReturn(Mono.just(true));

        StepVerifier.create(service.create(new CreateFranchiseRequest("Burger")))
                .expectError(DuplicateResourceException.class)
                .verify();

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Si el índice único rechaza el nombre, se traduce a DuplicateResourceException")
    void mapsDuplicateKeyFromIndex() {
        when(repository.existsByNameIgnoreCase("Burger")).thenReturn(Mono.just(false));
        when(repository.save(any(Franchise.class))).thenReturn(Mono.error(new DuplicateKeyException("E11000")));

        StepVerifier.create(service.create(new CreateFranchiseRequest("Burger")))
                .expectError(DuplicateResourceException.class)
                .verify();
    }

    @Test
    @DisplayName("Lista todas las franquicias")
    void findsAll() {
        when(repository.findAll()).thenReturn(Flux.just(franchise("f-1", "A"), franchise("f-2", "B")));

        StepVerifier.create(service.findAll())
                .expectNextMatches(r -> r.name().equals("A"))
                .expectNextMatches(r -> r.name().equals("B"))
                .verifyComplete();
    }

    @Test
    @DisplayName("Consultar una franquicia inexistente → 404")
    void findByIdNotFound() {
        when(repository.findById("no-existe")).thenReturn(Mono.empty());

        StepVerifier.create(service.findById("no-existe"))
                .expectError(ResourceNotFoundException.class)
                .verify();
    }

    @Test
    @DisplayName("Actualiza el nombre de la franquicia")
    void updatesName() {
        when(repository.existsByNameIgnoreCaseAndIdNot("Burger Colombia", FRANCHISE_ID)).thenReturn(Mono.just(false));
        when(repository.findById(FRANCHISE_ID)).thenReturn(Mono.just(franchise(FRANCHISE_ID, "Burger")));
        when(repository.save(any(Franchise.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(service.updateName(FRANCHISE_ID, new UpdateNameRequest(" Burger Colombia ")))
                .assertNext(response -> assertThat(response.name()).isEqualTo("Burger Colombia"))
                .verifyComplete();

        ArgumentCaptor<Franchise> saved = ArgumentCaptor.forClass(Franchise.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getName()).isEqualTo("Burger Colombia");
    }

    @Test
    @DisplayName("No renombra si otra franquicia ya usa ese nombre → 409")
    void updateNameRejectsDuplicate() {
        when(repository.existsByNameIgnoreCaseAndIdNot("Otra", FRANCHISE_ID)).thenReturn(Mono.just(true));

        StepVerifier.create(service.updateName(FRANCHISE_ID, new UpdateNameRequest("Otra")))
                .expectError(DuplicateResourceException.class)
                .verify();

        verify(repository, never()).save(any());
    }
}

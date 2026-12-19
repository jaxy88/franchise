package com.franchise.api.service.support;

import static com.franchise.api.support.TestData.FRANCHISE_ID;
import static com.franchise.api.support.TestData.franchise;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.franchise.api.exception.ResourceNotFoundException;
import com.franchise.api.model.Franchise;
import com.franchise.api.repository.FranchiseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.OptimisticLockingFailureException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class FranchiseUpdaterTest {

    @Mock
    private FranchiseRepository repository;

    private FranchiseUpdater updater;

    @BeforeEach
    void setUp() {
        updater = new FranchiseUpdater(repository);
    }

    @Test
    @DisplayName("modify aplica el cambio, guarda y devuelve el resultado del cambio")
    void modifySavesAndReturnsResult() {
        when(repository.findById(FRANCHISE_ID)).thenReturn(Mono.just(franchise(FRANCHISE_ID, "Burger")));
        when(repository.save(any(Franchise.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(updater.modify(FRANCHISE_ID, f -> {
                    f.setName("Nuevo");
                    return "ok";
                }))
                .expectNext("ok")
                .verifyComplete();

        verify(repository).save(any(Franchise.class));
    }

    @Test
    @DisplayName("Franquicia inexistente → 404 y no guarda")
    void modifyFailsWhenFranchiseMissing() {
        when(repository.findById(FRANCHISE_ID)).thenReturn(Mono.empty());

        StepVerifier.create(updater.modify(FRANCHISE_ID, f -> "ok"))
                .expectError(ResourceNotFoundException.class)
                .verify();

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Si el cambio lanza una excepción, no guarda nada")
    void modifyDoesNotSaveWhenChangeFails() {
        when(repository.findById(FRANCHISE_ID)).thenReturn(Mono.just(franchise(FRANCHISE_ID, "Burger")));

        StepVerifier.create(updater.modify(FRANCHISE_ID, f -> {
                    throw new IllegalStateException("regla de negocio");
                }))
                .expectError(IllegalStateException.class)
                .verify();

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Conflicto de versión: vuelve a leer la franquicia y reintenta")
    void retriesOnOptimisticLockingFailure() {
        // Cada lectura devuelve una copia nueva, como haría Mongo
        when(repository.findById(FRANCHISE_ID)).thenAnswer(inv -> Mono.just(franchise(FRANCHISE_ID, "Burger")));
        when(repository.save(any(Franchise.class)))
                .thenReturn(Mono.error(new OptimisticLockingFailureException("versión cambiada")))
                .thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(updater.update(FRANCHISE_ID, f -> f.setName("Nuevo")))
                .expectNextMatches(saved -> saved.getName().equals("Nuevo"))
                .verifyComplete();

        verify(repository, times(2)).findById(FRANCHISE_ID);
        verify(repository, times(2)).save(any(Franchise.class));
    }

    @Test
    @DisplayName("Si el conflicto persiste, al agotar los reintentos propaga el error original")
    void propagatesConflictAfterRetries() {
        when(repository.findById(FRANCHISE_ID)).thenAnswer(inv -> Mono.just(franchise(FRANCHISE_ID, "Burger")));
        when(repository.save(any(Franchise.class)))
                .thenReturn(Mono.error(new OptimisticLockingFailureException("versión cambiada")));

        StepVerifier.create(updater.update(FRANCHISE_ID, f -> f.setName("Nuevo")))
                .expectError(OptimisticLockingFailureException.class)
                .verify();

        // 1 intento + 3 reintentos
        verify(repository, times(4)).save(any(Franchise.class));
    }
}

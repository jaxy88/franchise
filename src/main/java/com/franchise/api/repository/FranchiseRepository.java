package com.franchise.api.repository;

import com.franchise.api.model.Franchise;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

/**
 * Repositorio reactivo de franquicias. Las sucursales y productos van embebidos,
 * así que todas las operaciones pasan por el documento de la franquicia.
 */
@Repository
public interface FranchiseRepository extends ReactiveMongoRepository<Franchise, String> {

    /** ¿Ya existe una franquicia con ese nombre? (sin distinguir mayúsculas) */
    Mono<Boolean> existsByNameIgnoreCase(String name);

    /** Igual que el anterior, pero sin contar la propia franquicia (para renombrar) */
    Mono<Boolean> existsByNameIgnoreCaseAndIdNot(String name, String id);
}

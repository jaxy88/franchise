package com.franchise.api.service.impl;

import com.franchise.api.dto.request.CreateFranchiseRequest;
import com.franchise.api.dto.request.UpdateNameRequest;
import com.franchise.api.dto.response.FranchiseResponse;
import com.franchise.api.exception.DuplicateResourceException;
import lombok.RequiredArgsConstructor;
import com.franchise.api.mapper.FranchiseMapper;
import com.franchise.api.model.Franchise;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import com.franchise.api.repository.FranchiseRepository;
import com.franchise.api.service.FranchiseService;
import com.franchise.api.service.support.FranchiseUpdater;

@Service
@RequiredArgsConstructor
public class FranchiseServiceImpl implements FranchiseService {

    private final FranchiseRepository repository;
    private final FranchiseUpdater updater;

    @Override
    public Mono<FranchiseResponse> create(CreateFranchiseRequest request) {
        String name = request.name().trim();
        return repository.existsByNameIgnoreCase(name)
                .flatMap(exists -> exists
                        ? Mono.<Franchise>error(DuplicateResourceException.franchise(name))
                        : repository.save(FranchiseMapper.toFranchise(request)))
                // Dos creaciones simultáneas: la segunda la frena el índice único
                .onErrorMap(DuplicateKeyException.class, e -> DuplicateResourceException.franchise(name))
                .map(FranchiseMapper::toResponse);
    }

    @Override
    public Flux<FranchiseResponse> findAll() {
        return repository.findAll().map(FranchiseMapper::toResponse);
    }

    @Override
    public Mono<FranchiseResponse> findById(String franchiseId) {
        return updater.findOrFail(franchiseId).map(FranchiseMapper::toResponse);
    }

    @Override
    public Mono<FranchiseResponse> updateName(String franchiseId, UpdateNameRequest request) {
        String name = request.name().trim();
        return repository.existsByNameIgnoreCaseAndIdNot(name, franchiseId)
                .flatMap(exists -> exists
                        ? Mono.<Franchise>error(DuplicateResourceException.franchise(name))
                        : updater.update(franchiseId, franchise -> franchise.setName(name)))
                .onErrorMap(DuplicateKeyException.class, e -> DuplicateResourceException.franchise(name))
                .map(FranchiseMapper::toResponse);
    }
}


package com.franchise.api.service.support;

import java.time.Duration;
import java.util.function.Consumer;
import java.util.function.Function;

import com.franchise.api.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import com.franchise.api.model.Franchise;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;
import com.franchise.api.repository.FranchiseRepository;

@Component
@RequiredArgsConstructor
public class FranchiseUpdater {

    private static final int MAX_RETRIES = 3;
    private static final Duration FIRST_BACKOFF = Duration.ofMillis(50);

    private final FranchiseRepository repository;

    public <T> Mono<T> modify(String franchiseId, Function<Franchise, T> change) {
        return Mono.defer(() -> findOrFail(franchiseId)
                        .flatMap(franchise -> {
                            T result = change.apply(franchise);
                            return repository.save(franchise).thenReturn(result);
                        }))
                .retryWhen(retryOnConflict());
    }

    public Mono<Franchise> update(String franchiseId, Consumer<Franchise> change) {
        return Mono.defer(() -> findOrFail(franchiseId)
                        .flatMap(franchise -> {
                            change.accept(franchise);
                            return repository.save(franchise);
                        }))
                .retryWhen(retryOnConflict());
    }

    public Mono<Franchise> findOrFail(String franchiseId) {
        return repository.findById(franchiseId)
                .switchIfEmpty(Mono.error(() -> ResourceNotFoundException.franchise(franchiseId)));
    }

    private static Retry retryOnConflict() {
        return Retry.backoff(MAX_RETRIES, FIRST_BACKOFF)
                .filter(OptimisticLockingFailureException.class::isInstance)
                .onRetryExhaustedThrow((spec, signal) -> signal.failure());
    }
}


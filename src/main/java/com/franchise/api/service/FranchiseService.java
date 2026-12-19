package com.franchise.api.service;


import com.franchise.api.dto.request.CreateFranchiseRequest;
import com.franchise.api.dto.request.UpdateNameRequest;
import com.franchise.api.dto.response.FranchiseResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface FranchiseService {

    Mono<FranchiseResponse> create(CreateFranchiseRequest request);

    Flux<FranchiseResponse> findAll();

    Mono<FranchiseResponse> findById(String franchiseId);

    Mono<FranchiseResponse> updateName(String franchiseId, UpdateNameRequest request);
}

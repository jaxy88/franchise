package com.franchise.api.service;


import com.franchise.api.dto.request.CreateBranchRequest;
import com.franchise.api.dto.request.UpdateNameRequest;
import com.franchise.api.dto.response.BranchResponse;
import reactor.core.publisher.Mono;

public interface BranchService {

    Mono<BranchResponse> addBranch(String franchiseId, CreateBranchRequest request);

    Mono<BranchResponse> updateName(String franchiseId, String branchId, UpdateNameRequest request);
}


package com.franchise.api.service.impl;


import com.franchise.api.dto.request.CreateBranchRequest;
import com.franchise.api.dto.request.UpdateNameRequest;
import com.franchise.api.dto.response.BranchResponse;
import lombok.RequiredArgsConstructor;
import com.franchise.api.mapper.FranchiseMapper;
import com.franchise.api.model.Branch;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import com.franchise.api.service.BranchService;
import com.franchise.api.service.support.FranchiseUpdater;

import static com.franchise.api.service.support.FranchiseRules.*;

@Service
@RequiredArgsConstructor
public class BranchServiceImpl implements BranchService {

    private final FranchiseUpdater updater;

    @Override
    public Mono<BranchResponse> addBranch(String franchiseId, CreateBranchRequest request) {
        return updater.modify(franchiseId, franchise -> {
                    Branch branch = FranchiseMapper.toBranch(request);
                    ensureUniqueBranchName(franchise, branch.getName(), null);
                    branches(franchise).add(branch);
                    return branch;
                })
                .map(FranchiseMapper::toResponse);
    }

    @Override
    public Mono<BranchResponse> updateName(String franchiseId, String branchId, UpdateNameRequest request) {
        String name = request.name().trim();
        return updater.modify(franchiseId, franchise -> {
                    Branch branch = findBranch(franchise, branchId);
                    ensureUniqueBranchName(franchise, name, branchId);
                    branch.setName(name);
                    return branch;
                })
                .map(FranchiseMapper::toResponse);
    }
}

package com.franchise.api.dto.response;

import java.time.Instant;
import java.util.List;


public record FranchiseResponse(
        String id,
        String name,
        List<BranchResponse> branches,
        Instant createdAt,
        Instant updatedAt
) {
}


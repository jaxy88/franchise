package com.franchise.api.dto.response;

public record TopStockProductResponse(
        String branchId,
        String branchName,
        String productId,
        String productName,
        Integer stock
) {
}


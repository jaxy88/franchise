package com.franchise.api.controller;


import com.franchise.api.dto.request.CreateBranchRequest;
import com.franchise.api.dto.request.UpdateNameRequest;
import com.franchise.api.dto.response.BranchResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import com.franchise.api.service.BranchService;

@Tag(name = "Sucursales")
@RestController
@RequestMapping("/api/v1/franchises/{franchiseId}/branches")
@RequiredArgsConstructor
public class BranchController {

    private final BranchService branchService;

    @Operation(summary = "Agregar una sucursal a una franquicia")
    @PostMapping
    public Mono<ResponseEntity<BranchResponse>> addBranch(@PathVariable String franchiseId,
                                                          @Valid @RequestBody CreateBranchRequest request) {
        return branchService.addBranch(franchiseId, request)
                .map(created -> ResponseEntity.status(HttpStatus.CREATED).body(created));
    }

    @Operation(summary = "Actualizar el nombre de una sucursal")
    @PatchMapping("/{branchId}/name")
    public Mono<ResponseEntity<BranchResponse>> updateName(@PathVariable String franchiseId,
                                                           @PathVariable String branchId,
                                                           @Valid @RequestBody UpdateNameRequest request) {
        return branchService.updateName(franchiseId, branchId, request).map(ResponseEntity::ok);
    }
}

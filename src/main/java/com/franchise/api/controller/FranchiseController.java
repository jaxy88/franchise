package com.franchise.api.controller;

import java.net.URI;

import com.franchise.api.dto.request.CreateFranchiseRequest;
import com.franchise.api.dto.request.UpdateNameRequest;
import com.franchise.api.dto.response.FranchiseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import com.franchise.api.service.FranchiseService;

@Tag(name = "Franquicias")
@RestController
@RequestMapping("/api/v1/franchises")
@RequiredArgsConstructor
public class FranchiseController {

    private final FranchiseService franchiseService;

    @Operation(summary = "Crear una franquicia")
    @PostMapping
    public Mono<ResponseEntity<FranchiseResponse>> create(@Valid @RequestBody CreateFranchiseRequest request) {
        return franchiseService.create(request)
                .map(created -> ResponseEntity
                        .created(URI.create("/api/v1/franchises/" + created.id()))
                        .body(created));
    }

    @Operation(summary = "Listar las franquicias")
    @GetMapping
    public Flux<FranchiseResponse> findAll() {
        return franchiseService.findAll();
    }

    @Operation(summary = "Consultar una franquicia con sus sucursales y productos")
    @GetMapping("/{franchiseId}")
    public Mono<ResponseEntity<FranchiseResponse>> findById(@PathVariable String franchiseId) {
        return franchiseService.findById(franchiseId).map(ResponseEntity::ok);
    }

    @Operation(summary = "Actualizar el nombre de una franquicia")
    @PatchMapping("/{franchiseId}/name")
    public Mono<ResponseEntity<FranchiseResponse>> updateName(@PathVariable String franchiseId,
                                                              @Valid @RequestBody UpdateNameRequest request) {
        return franchiseService.updateName(franchiseId, request).map(ResponseEntity::ok);
    }
}

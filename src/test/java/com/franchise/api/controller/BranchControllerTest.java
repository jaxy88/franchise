package com.franchise.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.List;

import com.franchise.api.dto.request.CreateBranchRequest;
import com.franchise.api.dto.request.UpdateNameRequest;
import com.franchise.api.dto.response.BranchResponse;
import com.franchise.api.exception.DuplicateResourceException;
import com.franchise.api.exception.ResourceNotFoundException;
import com.franchise.api.service.BranchService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

@WebFluxTest(controllers = BranchController.class)
class BranchControllerTest {

    private static final String BASE = "/api/v1/franchises/f-1/branches";

    @Autowired
    private WebTestClient client;

    @MockitoBean
    private BranchService branchService;

    @Test
    @DisplayName("POST agrega la sucursal: 201")
    void addBranchReturns201() {
        when(branchService.addBranch(eq("f-1"), any(CreateBranchRequest.class)))
                .thenReturn(Mono.just(new BranchResponse("b-1", "Centro", List.of())));

        client.post().uri(BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new CreateBranchRequest("Centro"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo("b-1")
                .jsonPath("$.name").isEqualTo("Centro");
    }

    @Test
    @DisplayName("POST a una franquicia inexistente: 404")
    void addBranchFranchiseNotFound() {
        when(branchService.addBranch(eq("f-1"), any(CreateBranchRequest.class)))
                .thenReturn(Mono.error(ResourceNotFoundException.franchise("f-1")));

        client.post().uri(BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new CreateBranchRequest("Centro"))
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("POST con nombre repetido: 409")
    void addBranchDuplicateReturns409() {
        when(branchService.addBranch(eq("f-1"), any(CreateBranchRequest.class)))
                .thenReturn(Mono.error(DuplicateResourceException.branch("Centro")));

        client.post().uri(BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new CreateBranchRequest("Centro"))
                .exchange()
                .expectStatus().isEqualTo(409);
    }

    @Test
    @DisplayName("PATCH /name actualiza el nombre de la sucursal: 200")
    void updateNameReturns200() {
        when(branchService.updateName(eq("f-1"), eq("b-1"), any(UpdateNameRequest.class)))
                .thenReturn(Mono.just(new BranchResponse("b-1", "Centro Histórico", List.of())));

        client.patch().uri(BASE + "/b-1/name")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new UpdateNameRequest("Centro Histórico"))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Centro Histórico");
    }

    @Test
    @DisplayName("PATCH /name con nombre vacío: 400")
    void updateNameBlankReturns400() {
        client.patch().uri(BASE + "/b-1/name")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new UpdateNameRequest(" "))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.details[0].field").isEqualTo("name");
    }
}

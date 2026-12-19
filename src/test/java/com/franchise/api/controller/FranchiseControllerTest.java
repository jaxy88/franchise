package com.franchise.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

import com.franchise.api.dto.request.CreateFranchiseRequest;
import com.franchise.api.dto.request.UpdateNameRequest;
import com.franchise.api.dto.response.FranchiseResponse;
import com.franchise.api.exception.DuplicateResourceException;
import com.franchise.api.exception.ResourceNotFoundException;
import com.franchise.api.service.FranchiseService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Prueba el controlador + validaciones Jakarta + GlobalExceptionHandler (sin Mongo) */
@WebFluxTest(controllers = FranchiseController.class)
class FranchiseControllerTest {

    private static final String BASE = "/api/v1/franchises";

    @Autowired
    private WebTestClient client;

    @MockitoBean
    private FranchiseService franchiseService;

    private static FranchiseResponse response(String id, String name) {
        return new FranchiseResponse(id, name, List.of(), Instant.now(), Instant.now());
    }

    @Test
    @DisplayName("POST crea la franquicia: 201 con Location")
    void createReturns201() {
        when(franchiseService.create(any(CreateFranchiseRequest.class)))
                .thenReturn(Mono.just(response("f-1", "Burger Planet")));

        client.post().uri(BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new CreateFranchiseRequest("Burger Planet"))
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().location(BASE + "/f-1")
                .expectBody()
                .jsonPath("$.id").isEqualTo("f-1")
                .jsonPath("$.name").isEqualTo("Burger Planet")
                .jsonPath("$.branches").isEmpty();
    }

    @Test
    @DisplayName("POST sin nombre: 400 con el detalle del campo y sin llamar al servicio")
    void createWithBlankNameReturns400() {
        client.post().uri(BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new CreateFranchiseRequest(""))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.path").isEqualTo(BASE)
                .jsonPath("$.details[0].field").isEqualTo("name");

        verify(franchiseService, never()).create(any());
    }

    @Test
    @DisplayName("POST con JSON mal formado: 400")
    void createWithMalformedJsonReturns400() {
        client.post().uri(BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{ \"name\": ")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400);
    }

    @Test
    @DisplayName("POST con nombre repetido: 409")
    void createDuplicateReturns409() {
        when(franchiseService.create(any(CreateFranchiseRequest.class)))
                .thenReturn(Mono.error(DuplicateResourceException.franchise("Burger")));

        client.post().uri(BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new CreateFranchiseRequest("Burger"))
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.status").isEqualTo(409)
                .jsonPath("$.message").isEqualTo("Ya existe una franquicia con el nombre 'Burger'");
    }

    @Test
    @DisplayName("GET lista las franquicias")
    void findAllReturnsList() {
        when(franchiseService.findAll()).thenReturn(Flux.just(response("f-1", "A"), response("f-2", "B")));

        client.get().uri(BASE)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(2)
                .jsonPath("$[1].name").isEqualTo("B");
    }

    @Test
    @DisplayName("GET por id inexistente: 404 con ErrorResponse")
    void findByIdNotFoundReturns404() {
        when(franchiseService.findById("no-existe"))
                .thenReturn(Mono.error(ResourceNotFoundException.franchise("no-existe")));

        client.get().uri(BASE + "/no-existe")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.error").isEqualTo("Not Found");
    }

    @Test
    @DisplayName("PATCH /name actualiza el nombre: 200")
    void updateNameReturns200() {
        when(franchiseService.updateName(eq("f-1"), any(UpdateNameRequest.class)))
                .thenReturn(Mono.just(response("f-1", "Burger Colombia")));

        client.patch().uri(BASE + "/f-1/name")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new UpdateNameRequest("Burger Colombia"))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Burger Colombia");
    }
}

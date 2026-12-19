package com.franchise.api.exception;


import java.util.List;

import com.franchise.api.dto.response.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebInputException;

/**
 * Traduce las excepciones a respuestas HTTP con un cuerpo {@link ErrorResponse} uniforme.
 * Spring elige el manejador de la excepción más específica (WebExchangeBindException antes que
 * ServerWebInputException, y esta antes que ResponseStatusException).
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 400: fallan las validaciones de Jakarta del @RequestBody (@NotBlank, @PositiveOrZero…) */
    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<ErrorResponse> handleValidation(WebExchangeBindException ex, ServerHttpRequest request) {
        List<ErrorResponse.FieldErrorDetail> details = ex.getFieldErrors().stream()
                .map(fe -> new ErrorResponse.FieldErrorDetail(fe.getField(), fe.getDefaultMessage()))
                .toList();
        return build(HttpStatus.BAD_REQUEST, "La petición tiene datos inválidos", request, details);
    }

    /** 400: JSON mal formado, tipos incorrectos o cuerpo vacío */
    @ExceptionHandler(ServerWebInputException.class)
    public ResponseEntity<ErrorResponse> handleBadInput(ServerWebInputException ex, ServerHttpRequest request) {
        return build(HttpStatus.BAD_REQUEST, "El cuerpo de la petición es inválido o está mal formado", request, List.of());
    }

    /** 404 */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex, ServerHttpRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request, List.of());
    }

    /** 409: nombre repetido (validado en el servicio) */
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateResourceException ex, ServerHttpRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request, List.of());
    }

    /** 409: el índice único de Mongo rechazó el nombre (dos peticiones simultáneas) */
    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateKey(DuplicateKeyException ex, ServerHttpRequest request) {
        return build(HttpStatus.CONFLICT, "Ya existe un registro con ese nombre", request, List.of());
    }

    /** 409: otra petición modificó la franquicia al mismo tiempo y se agotaron los reintentos */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponse> handleConcurrency(OptimisticLockingFailureException ex, ServerHttpRequest request) {
        return build(HttpStatus.CONFLICT, "La franquicia fue modificada por otra operación; intenta de nuevo", request, List.of());
    }

    /** Cualquier otro error con estado HTTP propio (405, 415…) */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleStatus(ResponseStatusException ex, ServerHttpRequest request) {
        String message = ex.getReason() != null ? ex.getReason() : ex.getMessage();
        return build(ex.getStatusCode(), message, request, List.of());
    }

    /** 500: error no controlado (el detalle va al log, no al cliente) */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, ServerHttpRequest request) {
        log.error("Error no controlado en {}", request.getPath().value(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error inesperado", request, List.of());
    }

    private ResponseEntity<ErrorResponse> build(HttpStatusCode status, String message, ServerHttpRequest request,
                                                List<ErrorResponse.FieldErrorDetail> details) {
        HttpStatus resolved = HttpStatus.resolve(status.value());
        String error = resolved != null ? resolved.getReasonPhrase() : String.valueOf(status.value());
        ErrorResponse body = ErrorResponse.of(status.value(), error, message, request.getPath().value(), details);
        return ResponseEntity.status(status).body(body);
    }
}
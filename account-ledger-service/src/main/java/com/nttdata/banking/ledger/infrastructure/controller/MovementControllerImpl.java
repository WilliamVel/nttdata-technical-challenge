package com.nttdata.banking.ledger.infrastructure.controller;

import com.nttdata.banking.ledger.application.dto.MovementRequest;
import com.nttdata.banking.ledger.application.dto.MovementResponse;
import com.nttdata.banking.ledger.application.port.MovementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequiredArgsConstructor
public class MovementControllerImpl implements MovementsApi {

    private final MovementService movementService;

    @Override
    public Mono<ResponseEntity<Flux<MovementResponse>>> getAllMovements(ServerWebExchange exchange) {
        return Mono.just(ResponseEntity.ok(movementService.findAll()));
    }

    @Override
    public Mono<ResponseEntity<MovementResponse>> registerMovement(
            Mono<MovementRequest> movementRequest, ServerWebExchange exchange) {
        String idempotencyKey = exchange.getRequest().getHeaders().getFirst("Idempotency-Key");
        return movementRequest
            .flatMap(req -> movementService.register(req, idempotencyKey))
            .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @Override
    public Mono<ResponseEntity<MovementResponse>> getMovementById(Long id, ServerWebExchange exchange) {
        return movementService.findById(id)
            .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<Void>> deleteMovement(Long id, ServerWebExchange exchange) {
        return movementService.delete(id)
            .thenReturn(ResponseEntity.<Void>noContent().build());
    }
}

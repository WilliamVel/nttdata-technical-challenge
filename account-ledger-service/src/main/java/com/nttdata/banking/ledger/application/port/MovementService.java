package com.nttdata.banking.ledger.application.port;

import com.nttdata.banking.ledger.application.dto.MovementRequest;
import com.nttdata.banking.ledger.application.dto.MovementResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface MovementService {
    Mono<MovementResponse> register(MovementRequest request, String idempotencyKey);
    Mono<MovementResponse> findById(Long id);
    Flux<MovementResponse> findAll();
    Mono<Void> delete(Long id);
}

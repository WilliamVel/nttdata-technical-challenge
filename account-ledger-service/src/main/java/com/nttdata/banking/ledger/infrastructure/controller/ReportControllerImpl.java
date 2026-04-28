package com.nttdata.banking.ledger.infrastructure.controller;

import com.nttdata.banking.ledger.application.dto.AccountStatementResponse;
import com.nttdata.banking.ledger.application.port.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

@Slf4j
@RestController
@RequiredArgsConstructor
public class ReportControllerImpl implements ReportsApi {

    private final ReportService reportService;

    @Override
    public Mono<ResponseEntity<AccountStatementResponse>> getAccountStatement(
            Long clientId, LocalDate startDate, LocalDate endDate, ServerWebExchange exchange) {
        return reportService.generateStatement(clientId, startDate, endDate)
            .map(ResponseEntity::ok);
    }
}

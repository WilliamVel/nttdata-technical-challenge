package com.nttdata.banking.ledger.application.port;

import com.nttdata.banking.ledger.application.dto.AccountStatementResponse;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

public interface ReportService {
    Mono<AccountStatementResponse> generateStatement(Long clientId, LocalDate startDate, LocalDate endDate);
}

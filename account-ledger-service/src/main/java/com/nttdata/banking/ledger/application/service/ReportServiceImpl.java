package com.nttdata.banking.ledger.application.service;

import com.nttdata.banking.ledger.application.dto.AccountStatementDetail;
import com.nttdata.banking.ledger.application.dto.AccountStatementResponse;
import com.nttdata.banking.ledger.application.port.ReportService;
import com.nttdata.banking.ledger.domain.exception.CustomerNotFoundException;
import com.nttdata.banking.ledger.domain.model.CustomerCache;
import com.nttdata.banking.ledger.domain.repository.AccountRepository;
import com.nttdata.banking.ledger.domain.repository.CustomerCacheRepository;
import com.nttdata.banking.ledger.domain.repository.MovementRepository;
import com.nttdata.banking.ledger.infrastructure.mapper.MovementMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final AccountRepository accountRepository;
    private final MovementRepository movementRepository;
    private final CustomerCacheRepository customerCacheRepository;
    private final MovementMapper movementMapper;

    @Override
    public Mono<AccountStatementResponse> generateStatement(Long clientId, LocalDate startDate, LocalDate endDate) {
        return Mono.deferContextual(ctx -> Mono.fromCallable(() -> {
            MDC.put("traceId", ctx.getOrDefault("traceId", "no-trace"));
            MDC.put("clientIp", ctx.getOrDefault("clientIp", "unknown"));

            CustomerCache customer = customerCacheRepository.findByCustomerId(clientId)
                .orElseThrow(() -> new CustomerNotFoundException(clientId));

            LocalDateTime from = startDate.atStartOfDay();
            LocalDateTime to = endDate.plusDays(1).atStartOfDay();

            List<AccountStatementDetail> details = accountRepository.findByCustomerId(clientId).stream()
                .map(account -> {
                    var movements = movementRepository
                        .findByAccountIdAndDateBetween(account.getId(), from, to)
                        .stream()
                        .map(movementMapper::toResponse)
                        .toList();

                    AccountStatementDetail detail = new AccountStatementDetail();
                    detail.setAccountNumber(account.getAccountNumber());
                    detail.setAccountType(account.getAccountType().name());
                    detail.setInitialBalance(account.getInitialBalance());
                    detail.setAvailableBalance(account.getAvailableBalance());
                    detail.setStatus(account.getStatus());
                    detail.setMovements(movements);
                    return detail;
                })
                .toList();

            AccountStatementResponse response = new AccountStatementResponse();
            response.setClientId(clientId);
            response.setClientName(customer.getName());
            response.setStartDate(startDate);
            response.setEndDate(endDate);
            response.setAccounts(details);

            log.info("Statement generated for clientId={}, period={}/{}", clientId, startDate, endDate);
            return response;
        }).subscribeOn(Schedulers.boundedElastic()));
    }
}

package com.nttdata.banking.ledger.application.service;

import com.nttdata.banking.ledger.application.dto.MovementRequest;
import com.nttdata.banking.ledger.application.dto.MovementResponse;
import com.nttdata.banking.ledger.domain.exception.AccountNotFoundException;
import com.nttdata.banking.ledger.domain.exception.InsufficientFundsException;
import com.nttdata.banking.ledger.domain.exception.MovementNotFoundException;
import com.nttdata.banking.ledger.domain.model.Account;
import com.nttdata.banking.ledger.domain.model.AccountType;
import com.nttdata.banking.ledger.domain.model.Movement;
import com.nttdata.banking.ledger.domain.model.MovementType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nttdata.banking.ledger.domain.repository.AccountRepository;
import com.nttdata.banking.ledger.domain.repository.IdempotencyKeyRepository;
import com.nttdata.banking.ledger.domain.repository.MovementRepository;
import com.nttdata.banking.ledger.infrastructure.mapper.MovementMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovementServiceImplTest {

    @Mock private MovementRepository movementRepository;
    @Mock private AccountRepository accountRepository;
    @Mock private MovementMapper movementMapper;
    @Mock private IdempotencyKeyRepository idempotencyKeyRepository;
    @Mock private ObjectMapper objectMapper;

    @InjectMocks private MovementServiceImpl movementService;

    private Account account;

    @BeforeEach
    void setUp() {
        account = Account.builder()
            .id(1L)
            .accountNumber("478758")
            .accountType(AccountType.SAVINGS)
            .initialBalance(new BigDecimal("2000.00"))
            .availableBalance(new BigDecimal("2000.00"))
            .status(true)
            .customerId(1L)
            .build();
    }

    @Test
    void register_debit_reducesBalance() {
        MovementRequest request = new MovementRequest();
        request.setAccountId(1L);
        request.setMovementType(MovementRequest.MovementTypeEnum.DEBIT);
        request.setValue(new BigDecimal("575.00"));

        Movement savedMovement = Movement.builder()
            .id(1L)
            .date(LocalDateTime.now())
            .movementType(MovementType.DEBIT)
            .value(new BigDecimal("575.00"))
            .balance(new BigDecimal("1425.00"))
            .accountId(1L)
            .build();

        MovementResponse expectedResponse = new MovementResponse();
        expectedResponse.setId(1L);
        expectedResponse.setValue(new BigDecimal("575.00"));
        expectedResponse.setBalance(new BigDecimal("1425.00"));

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(accountRepository.save(any())).thenReturn(account);
        when(movementRepository.save(any())).thenReturn(savedMovement);
        when(movementMapper.toResponse(savedMovement)).thenReturn(expectedResponse);

        StepVerifier.create(movementService.register(request, null))
            .assertNext(response -> {
                assertThat(response.getBalance()).isEqualByComparingTo(new BigDecimal("1425.00"));
                assertThat(response.getValue()).isEqualByComparingTo(new BigDecimal("575.00"));
            })
            .verifyComplete();

        verify(accountRepository).save(argThat(a ->
            a.getAvailableBalance().compareTo(new BigDecimal("1425.00")) == 0));
    }

    @Test
    void register_credit_increasesBalance() {
        MovementRequest request = new MovementRequest();
        request.setAccountId(1L);
        request.setMovementType(MovementRequest.MovementTypeEnum.CREDIT);
        request.setValue(new BigDecimal("500.00"));

        Movement savedMovement = Movement.builder()
            .id(2L)
            .date(LocalDateTime.now())
            .movementType(MovementType.CREDIT)
            .value(new BigDecimal("500.00"))
            .balance(new BigDecimal("2500.00"))
            .accountId(1L)
            .build();

        MovementResponse expectedResponse = new MovementResponse();
        expectedResponse.setId(2L);
        expectedResponse.setValue(new BigDecimal("500.00"));
        expectedResponse.setBalance(new BigDecimal("2500.00"));

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(accountRepository.save(any())).thenReturn(account);
        when(movementRepository.save(any())).thenReturn(savedMovement);
        when(movementMapper.toResponse(savedMovement)).thenReturn(expectedResponse);

        StepVerifier.create(movementService.register(request, null))
            .assertNext(response -> {
                assertThat(response.getBalance()).isEqualByComparingTo(new BigDecimal("2500.00"));
                assertThat(response.getValue()).isEqualByComparingTo(new BigDecimal("500.00"));
            })
            .verifyComplete();

        verify(accountRepository).save(argThat(a ->
            a.getAvailableBalance().compareTo(new BigDecimal("2500.00")) == 0));
    }

    @Test
    void register_debit_insufficientFunds_throwsException() {
        MovementRequest request = new MovementRequest();
        request.setAccountId(1L);
        request.setMovementType(MovementRequest.MovementTypeEnum.DEBIT);
        request.setValue(new BigDecimal("9999.00"));

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        StepVerifier.create(movementService.register(request, null))
            .expectError(InsufficientFundsException.class)
            .verify();

        verify(movementRepository, never()).save(any());
    }

    @Test
    void register_debit_exactBalance_drainToZero() {
        MovementRequest request = new MovementRequest();
        request.setAccountId(1L);
        request.setMovementType(MovementRequest.MovementTypeEnum.DEBIT);
        request.setValue(new BigDecimal("2000.00"));

        Movement savedMovement = Movement.builder()
            .id(3L)
            .date(LocalDateTime.now())
            .movementType(MovementType.DEBIT)
            .value(new BigDecimal("2000.00"))
            .balance(BigDecimal.ZERO)
            .accountId(1L)
            .build();

        MovementResponse expectedResponse = new MovementResponse();
        expectedResponse.setId(3L);
        expectedResponse.setValue(new BigDecimal("2000.00"));
        expectedResponse.setBalance(BigDecimal.ZERO);

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(accountRepository.save(any())).thenReturn(account);
        when(movementRepository.save(any())).thenReturn(savedMovement);
        when(movementMapper.toResponse(savedMovement)).thenReturn(expectedResponse);

        StepVerifier.create(movementService.register(request, null))
            .assertNext(response ->
                assertThat(response.getBalance()).isEqualByComparingTo(BigDecimal.ZERO))
            .verifyComplete();

        verify(accountRepository).save(argThat(a ->
            a.getAvailableBalance().compareTo(BigDecimal.ZERO) == 0));
    }

    @Test
    void register_accountNotFound_throwsException() {
        MovementRequest request = new MovementRequest();
        request.setAccountId(99L);
        request.setMovementType(MovementRequest.MovementTypeEnum.DEBIT);
        request.setValue(new BigDecimal("100.00"));

        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        StepVerifier.create(movementService.register(request, null))
            .expectError(AccountNotFoundException.class)
            .verify();
    }

    @Test
    void delete_existingMovement_callsDeactivate() {
        Movement movement = Movement.builder()
            .id(1L)
            .movementType(MovementType.DEBIT)
            .value(new BigDecimal("100.00"))
            .balance(new BigDecimal("1900.00"))
            .accountId(1L)
            .active(true)
            .build();

        when(movementRepository.findById(1L)).thenReturn(Optional.of(movement));

        StepVerifier.create(movementService.delete(1L))
            .verifyComplete();

        verify(movementRepository).deactivate(1L);
        verify(movementRepository, never()).findById(argThat(id -> !id.equals(1L)));
    }

    @Test
    void delete_notFound_throwsException() {
        when(movementRepository.findById(99L)).thenReturn(Optional.empty());

        StepVerifier.create(movementService.delete(99L))
            .expectError(MovementNotFoundException.class)
            .verify();

        verify(movementRepository, never()).deactivate(any());
    }
}

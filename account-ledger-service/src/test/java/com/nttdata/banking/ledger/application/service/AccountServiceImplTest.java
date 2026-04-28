package com.nttdata.banking.ledger.application.service;

import com.nttdata.banking.ledger.application.dto.AccountRequest;
import com.nttdata.banking.ledger.application.dto.AccountResponse;
import com.nttdata.banking.ledger.domain.exception.AccountNotFoundException;
import com.nttdata.banking.ledger.domain.model.Account;
import com.nttdata.banking.ledger.domain.model.AccountType;
import com.nttdata.banking.ledger.domain.repository.AccountRepository;
import com.nttdata.banking.ledger.infrastructure.mapper.AccountMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock private AccountRepository accountRepository;
    @Mock private AccountMapper accountMapper;

    @InjectMocks private AccountServiceImpl accountService;

    @Test
    void create_setsAvailableBalanceFromInitialBalance() {
        AccountRequest request = new AccountRequest();
        request.setAccountNumber("123456");
        request.setAccountType(AccountRequest.AccountTypeEnum.SAVINGS);
        request.setInitialBalance(new BigDecimal("1000.00"));
        request.setStatus(true);
        request.setCustomerId(1L);

        Account mapped = Account.builder()
            .accountNumber("123456")
            .accountType(AccountType.SAVINGS)
            .initialBalance(new BigDecimal("1000.00"))
            .status(true)
            .customerId(1L)
            .build();

        Account saved = Account.builder()
            .id(1L)
            .accountNumber("123456")
            .accountType(AccountType.SAVINGS)
            .initialBalance(new BigDecimal("1000.00"))
            .availableBalance(new BigDecimal("1000.00"))
            .status(true)
            .customerId(1L)
            .build();

        AccountResponse expectedResponse = new AccountResponse();
        expectedResponse.setId(1L);
        expectedResponse.setAccountNumber("123456");
        expectedResponse.setInitialBalance(new BigDecimal("1000.00"));

        when(accountMapper.toEntity(request)).thenReturn(mapped);
        when(accountRepository.save(any())).thenReturn(saved);
        when(accountMapper.toResponse(saved)).thenReturn(expectedResponse);

        StepVerifier.create(accountService.create(request))
            .assertNext(response -> {
                assertThat(response.getId()).isEqualTo(1L);
                assertThat(response.getAccountNumber()).isEqualTo("123456");
            })
            .verifyComplete();

        // availableBalance must be set equal to initialBalance on creation
        verify(accountRepository).save(argThat(a ->
            a.getAvailableBalance().compareTo(new BigDecimal("1000.00")) == 0));
    }

    @Test
    void findById_notFound_throwsException() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        StepVerifier.create(accountService.findById(99L))
            .expectError(AccountNotFoundException.class)
            .verify();
    }

    @Test
    void findById_found_returnsResponse() {
        Account account = Account.builder()
            .id(1L)
            .accountNumber("478758")
            .accountType(AccountType.SAVINGS)
            .initialBalance(new BigDecimal("2000.00"))
            .availableBalance(new BigDecimal("2000.00"))
            .status(true)
            .customerId(1L)
            .build();

        AccountResponse expectedResponse = new AccountResponse();
        expectedResponse.setId(1L);
        expectedResponse.setAccountNumber("478758");

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(accountMapper.toResponse(account)).thenReturn(expectedResponse);

        StepVerifier.create(accountService.findById(1L))
            .assertNext(response -> assertThat(response.getId()).isEqualTo(1L))
            .verifyComplete();
    }

    @Test
    void delete_notFound_throwsException() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        StepVerifier.create(accountService.delete(99L))
            .expectError(AccountNotFoundException.class)
            .verify();

        verify(accountRepository, never()).deleteById(any());
    }
}

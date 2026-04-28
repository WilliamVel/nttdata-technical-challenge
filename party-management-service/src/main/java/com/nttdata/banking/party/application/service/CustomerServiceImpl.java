package com.nttdata.banking.party.application.service;

import com.nttdata.banking.party.application.dto.CustomerRequest;
import com.nttdata.banking.party.application.dto.CustomerResponse;
import com.nttdata.banking.party.application.port.CustomerService;
import com.nttdata.banking.party.domain.exception.CustomerNotFoundException;
import com.nttdata.banking.party.domain.model.Customer;
import com.nttdata.banking.party.domain.repository.CustomerRepository;
import com.nttdata.banking.party.infrastructure.mapper.CustomerMapper;
import com.nttdata.banking.party.infrastructure.messaging.CustomerEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;
    private final CustomerEventPublisher eventPublisher;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public Mono<CustomerResponse> create(CustomerRequest request) {
        return Mono.deferContextual(ctx -> Mono.fromCallable(() -> {
            MDC.put("traceId", ctx.getOrDefault("traceId", "no-trace"));
            MDC.put("clientIp", ctx.getOrDefault("clientIp", "unknown"));
            Customer customer = customerMapper.toEntity(request);
            customer.setPassword(passwordEncoder.encode(request.getPassword()));
            Customer saved = customerRepository.save(customer);
            log.info("Customer created with id={}", saved.getId());
            eventPublisher.publishCreated(saved);
            return customerMapper.toResponse(saved);
        }).subscribeOn(Schedulers.boundedElastic()));
    }

    @Override
    public Mono<CustomerResponse> findById(Long id) {
        return Mono.fromCallable(() ->
            customerRepository.findById(id)
                .map(customerMapper::toResponse)
                .orElseThrow(() -> new CustomerNotFoundException(id))
        ).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Flux<CustomerResponse> findAll() {
        return Mono.fromCallable(customerRepository::findAll)
            .subscribeOn(Schedulers.boundedElastic())
            .flatMapIterable(list -> list)
            .map(customerMapper::toResponse);
    }

    @Override
    @Transactional
    public Mono<CustomerResponse> update(Long id, CustomerRequest request) {
        return Mono.deferContextual(ctx -> Mono.fromCallable(() -> {
            MDC.put("traceId", ctx.getOrDefault("traceId", "no-trace"));
            MDC.put("clientIp", ctx.getOrDefault("clientIp", "unknown"));
            Customer existing = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
            customerMapper.updateEntity(request, existing);
            if (request.getPassword() != null && !request.getPassword().isBlank()) {
                existing.setPassword(passwordEncoder.encode(request.getPassword()));
            }
            Customer saved = customerRepository.save(existing);
            log.info("Customer updated with id={}", saved.getId());
            eventPublisher.publishUpdated(saved);
            return customerMapper.toResponse(saved);
        }).subscribeOn(Schedulers.boundedElastic()));
    }

    @Override
    @Transactional
    public Mono<Void> delete(Long id) {
        return Mono.deferContextual(ctx -> Mono.<Void>fromRunnable(() -> {
            MDC.put("traceId", ctx.getOrDefault("traceId", "no-trace"));
            MDC.put("clientIp", ctx.getOrDefault("clientIp", "unknown"));
            customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
            customerRepository.deleteById(id);
            log.info("Customer deleted with id={}", id);
            eventPublisher.publishDeleted(id);
        }).subscribeOn(Schedulers.boundedElastic()));
    }
}

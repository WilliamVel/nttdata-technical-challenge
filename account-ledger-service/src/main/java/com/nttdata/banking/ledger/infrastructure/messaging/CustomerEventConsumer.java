package com.nttdata.banking.ledger.infrastructure.messaging;

import com.nttdata.banking.ledger.domain.model.CustomerCache;
import com.nttdata.banking.ledger.domain.repository.CustomerCacheRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerEventConsumer {

    private final CustomerCacheRepository customerCacheRepository;

    @Transactional
    @KafkaListener(topics = "customer-events", groupId = "account-ledger-service")
    public void consume(CustomerEvent event) {
        log.info("Received customer event: customerId={}, operation={}", event.getCustomerId(), event.getOperation());

        switch (event.getOperation()) {
            case "CREATED", "UPDATED" -> {
                CustomerCache cache = customerCacheRepository.findByCustomerId(event.getCustomerId())
                    .orElse(CustomerCache.builder().customerId(event.getCustomerId()).build());
                cache.setName(event.getName());
                cache.setIdentification(event.getIdentification());
                customerCacheRepository.save(cache);
                log.info("Customer cache upserted for customerId={}", event.getCustomerId());
            }
            case "DELETED" -> customerCacheRepository.findByCustomerId(event.getCustomerId())
                .ifPresent(cache -> {
                    customerCacheRepository.deleteById(cache.getId());
                    log.info("Customer cache deleted for customerId={}", event.getCustomerId());
                });
            default -> log.warn("Unknown customer event operation: {}", event.getOperation());
        }
    }
}

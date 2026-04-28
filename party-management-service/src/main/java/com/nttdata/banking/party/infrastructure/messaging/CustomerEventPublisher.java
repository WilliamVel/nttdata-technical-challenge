package com.nttdata.banking.party.infrastructure.messaging;

import com.nttdata.banking.party.domain.model.Customer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerEventPublisher {

    private static final String TOPIC = "customer-events";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishCreated(Customer customer) {
        publish(customer, "CREATED");
    }

    public void publishUpdated(Customer customer) {
        publish(customer, "UPDATED");
    }

    public void publishDeleted(Long customerId) {
        send(CustomerEvent.builder()
            .customerId(customerId)
            .operation("DELETED")
            .build());
    }

    private void publish(Customer customer, String operation) {
        send(CustomerEvent.builder()
            .customerId(customer.getId())
            .name(customer.getName())
            .identification(customer.getIdentification())
            .operation(operation)
            .build());
    }

    private void send(CustomerEvent event) {
        kafkaTemplate.send(TOPIC, String.valueOf(event.getCustomerId()), event)
            .whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("Failed to publish customer event: customerId={}, operation={}",
                        event.getCustomerId(), event.getOperation(), ex);
                } else {
                    log.info("Published customer event: customerId={}, operation={}",
                        event.getCustomerId(), event.getOperation());
                }
            });
    }
}

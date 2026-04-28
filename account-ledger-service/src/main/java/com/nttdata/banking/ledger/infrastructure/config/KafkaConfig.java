package com.nttdata.banking.ledger.infrastructure.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Slf4j
@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic customerEventsTopic() {
        return TopicBuilder.name("customer-events")
            .partitions(3)
            .replicas(1)
            .build();
    }

    @Bean
    public NewTopic customerEventsDltTopic() {
        return TopicBuilder.name("customer-events.DLT")
            .partitions(1)
            .replicas(1)
            .build();
    }

    @Bean
    public DefaultErrorHandler errorHandler(KafkaTemplate<String, Object> kafkaTemplate) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate,
            (record, ex) -> {
                log.error("Sending to DLT: topic={} partition={} offset={} error={}",
                    record.topic(), record.partition(), record.offset(), ex.getMessage());
                return new TopicPartition("customer-events.DLT", 0);
            });

        FixedBackOff backOff = new FixedBackOff(5_000L, 3L);
        return new DefaultErrorHandler(recoverer, backOff);
    }
}

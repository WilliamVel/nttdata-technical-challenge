package com.nttdata.banking.ledger.integration;

import com.nttdata.banking.ledger.domain.model.Account;
import com.nttdata.banking.ledger.domain.model.AccountType;
import com.nttdata.banking.ledger.infrastructure.persistence.AccountJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MovementIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.6.0"));

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
    }

    @LocalServerPort
    private int port;

    @Autowired
    private AccountJpaRepository accountRepository;

    private WebTestClient webTestClient;
    private Long accountId;

    @BeforeEach
    void setUp() {
        webTestClient = WebTestClient.bindToServer()
            .baseUrl("http://localhost:" + port)
            .build();
        accountRepository.deleteAll();

        Account account = Account.builder()
            .accountNumber("478758")
            .accountType(AccountType.SAVINGS)
            .initialBalance(new BigDecimal("2000.00"))
            .availableBalance(new BigDecimal("2000.00"))
            .status(true)
            .customerId(1L)
            .build();

        accountId = accountRepository.save(account).getId();
    }

    @Test
    void registerDebitMovement_reducesAvailableBalance() {
        String requestBody = """
            {
              "accountId": %d,
              "movementType": "DEBIT",
              "value": 575.00
            }
            """.formatted(accountId);

        webTestClient.post()
            .uri("/api/v1/movements")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isCreated()
            .expectBody()
            .jsonPath("$.balance").isEqualTo(1425.00)
            .jsonPath("$.value").isEqualTo(575.00);
    }

    @Test
    void deleteMovement_softDelete_notVisibleAfterDelete() {
        String requestBody = """
            {
              "accountId": %d,
              "movementType": "CREDIT",
              "value": 100.00
            }
            """.formatted(accountId);

        var created = webTestClient.post()
            .uri("/api/v1/movements")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isCreated()
            .expectBody(com.nttdata.banking.ledger.application.dto.MovementResponse.class)
            .returnResult()
            .getResponseBody();

        Long createdId = created.getId();

        webTestClient.delete()
            .uri("/api/v1/movements/" + createdId)
            .exchange()
            .expectStatus().isNoContent();

        webTestClient.get()
            .uri("/api/v1/movements/" + createdId)
            .exchange()
            .expectStatus().isNotFound();
    }

    @Test
    void registerDebitMovement_insufficientFunds_returns422() {
        String requestBody = """
            {
              "accountId": %d,
              "movementType": "DEBIT",
              "value": 9999.00
            }
            """.formatted(accountId);

        webTestClient.post()
            .uri("/api/v1/movements")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isEqualTo(422);
    }
}

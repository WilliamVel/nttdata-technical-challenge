# NTT Banking — Technical Challenge

Backend solution for the NTT Data technical challenge. Two independent microservices implementing a banking domain with asynchronous communication, clean architecture, and production-minded engineering decisions.

---

## Services

| Service | Port | Responsibility |
|---------|------|----------------|
| `party-management-service` | 8081 | Person and Customer lifecycle |
| `account-ledger-service` | 8082 | Account, Movement lifecycle and account statements |

---

## Tech Stack

- Java 21
- Spring Boot 4.0.6 + Spring WebFlux (reactive, non-blocking)
- Spring Data JPA (blocking I/O offloaded to `boundedElastic` scheduler)
- PostgreSQL 16 (one database per service)
- Apache Kafka (asynchronous integration between services)
- MapStruct + Lombok
- OpenAPI Generator (Contract First)
- Docker + Docker Compose
- Testcontainers (integration tests)

---

## Running Locally

**Prerequisites**: Docker and Docker Compose installed.

```bash
git clone <repo-url>
cd reto-tecnico

docker compose up --build
```

Services are available at:
- Party Management: http://localhost:8081/api/v1
- Account Ledger: http://localhost:8082/api/v1
- Swagger UI (Party): http://localhost:8081/swagger-ui.html
- Swagger UI (Ledger): http://localhost:8082/swagger-ui.html

Startup order is handled automatically — services wait for their databases and Kafka to pass health checks before starting.

---

## API Endpoints

### Party Management Service — `localhost:8081/api/v1`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/customers` | List all customers |
| POST | `/customers` | Create a customer |
| GET | `/customers/{id}` | Get customer by ID |
| PUT | `/customers/{id}` | Update customer |
| DELETE | `/customers/{id}` | Delete customer |

### Account Ledger Service — `localhost:8082/api/v1`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/accounts` | List all accounts |
| POST | `/accounts` | Create an account |
| GET | `/accounts/{id}` | Get account by ID |
| PUT | `/accounts/{id}` | Update account |
| DELETE | `/accounts/{id}` | Delete account |
| GET | `/movements` | List all movements |
| POST | `/movements` | Register a movement |
| GET | `/movements/{id}` | Get movement by ID |
| PUT | `/movements/{id}` | Update movement |
| DELETE | `/movements/{id}` | Delete movement |
| GET | `/reports/{clientId}?startDate=yyyy-MM-dd&endDate=yyyy-MM-dd` | Account statement |

Import `ntt-banking.postman_collection.json` for a ready-to-use request collection.

---

## Error Handling

All exceptions are centralized in `GlobalExceptionHandler` (`@RestControllerAdvice`):

| Scenario | HTTP Status |
|----------|-------------|
| Resource not found | 404 Not Found |
| Insufficient funds | 422 Unprocessable Entity |
| Duplicate key / constraint violation | 409 Conflict |
| Validation failure | 400 Bad Request |
| Unknown route | 404 Not Found |
| Unexpected error | 500 Internal Server Error |

---

## Testing

```bash
# Unit tests
cd party-management-service && ./mvnw test
cd account-ledger-service && ./mvnw test
```

- **Unit tests**: cover debit, credit, insufficient funds, account not found, and balance update verification
- **Integration test** (`MovementIntegrationTest`): spins up real PostgreSQL and Kafka via Testcontainers, tests the full HTTP → service → DB flow with no mocks

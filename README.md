# reto-tecnico

Repositorio de un reto técnico con 2 microservicios Spring Boot para desafío backend.

## Estructura

- `account-ledger-service/`: cuentas y movimientos
- `party-management-service/`: personas y clientes

## Requisitos minimos

- Java 17 o mayor
- Maven Wrapper (incluido)
- Docker y Docker Compose (opcional para entorno local)

## Ejecutar servicios en local

### account-ledger-service

```bash
cd /Users/wiliveliz/Documents/LEARN/NTT/reto-tecnico/account-ledger-service
./mvnw spring-boot:run
```

### party-management-service

```bash
cd /Users/wiliveliz/Documents/LEARN/NTT/reto-tecnico/party-management-service
./mvnw spring-boot:run
```

## Tests rapidos

```bash
cd /Users/wiliveliz/Documents/LEARN/NTT/reto-tecnico/account-ledger-service
./mvnw test

cd /Users/wiliveliz/Documents/LEARN/NTT/reto-tecnico/party-management-service
./mvnw test
```


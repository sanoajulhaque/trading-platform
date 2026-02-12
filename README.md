# Trading Platform MVP (Spring Boot)

This project is a Spring Boot 3 (Java 17, Maven) trading platform MVP focused on core trading APIs.

## Features
- Orders: create, list, get, cancel
- Executions: record fills for an order
- Positions: derived per account and symbol
- OpenAPI UI at `/swagger-ui.html`

## Prerequisites
- Java 17
- Maven 3.9+
- PostgreSQL

## Configure Database
Set environment variables or edit `application.yml`:

- `DB_URL` (example: `jdbc:postgresql://localhost:5432/trading`)
- `DB_USERNAME`
- `DB_PASSWORD`

## Run
```bash
mvn spring-boot:run
```

## Use H2 In-Memory DB
H2 is the default for local development (profile: `local`).
You can also use the `dev` profile explicitly:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

H2 console: `http://localhost:8080/h2-console`

## Use PostgreSQL (Prod Profile)
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

## API Docs
Open `http://localhost:8080/swagger-ui.html`

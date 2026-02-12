# Interview Notes (Spring Boot + Microservices)

## Spring Boot Basics
- Auto-configuration: starters + classpath drive defaults; override via `application.yml`.
- Component scanning: `@SpringBootApplication` enables `@Component`, `@Service`, `@Repository` discovery.
- Profiles: `spring.profiles.active` toggles environment-specific configs.

## REST API
- Controllers map HTTP to domain; DTOs keep API stable.
- Use `@Valid` + Bean Validation for request constraints.
- Status codes: 201 for create, 400 for validation, 404 for missing.

## Spring Data JPA
- Repositories extend `JpaRepository` for CRUD.
- Entities map to tables; `@Enumerated(EnumType.STRING)` avoids ordinal pitfalls.
- Transactions: write methods are `@Transactional` to ensure atomicity.

## Transactions
- Default propagation is REQUIRED; read-only hints allow optimizations.
- Rollback on unchecked exceptions.
- Keep transaction boundaries in service layer, not controllers.

## Error Handling
- Centralized via `@RestControllerAdvice`.
- Map domain errors to HTTP responses consistently.

## Microservices Concepts
- Split by bounded context (orders, executions, positions) when scale grows.
- Communication: synchronous REST for queries, async events for state changes.
- Data ownership: each service owns its database to avoid tight coupling.

## Fintech Domain Notes
- Orders vs executions: order is intent, execution is fill.
- Positions: derived from executions; enforce idempotency for executions.
- Precision: use `BigDecimal` and fixed scale for money/quantity.

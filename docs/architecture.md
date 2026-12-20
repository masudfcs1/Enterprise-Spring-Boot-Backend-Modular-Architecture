# Architecture Overview

## Style: Strict Modular Monolith

The platform combines **Domain-Driven Design (DDD)**, **Clean / Hexagonal Architecture**, and **Spring Modulith** inside a single deployable Spring Boot 3.4 application.

### Why Modular Monolith?
- Strong compile-time and test-time module encapsulation without distributed system overhead.
- Transactional consistency within each module and reliable async integration via Spring Modulith's transactional `event_publication` table.
- Straightforward extraction path if a specific bounded context ever requires independent scaling.

### Internal Module Layout
Every business module (`identity`, `user`, `organization`, `notification`, `file`, `audit`) follows the same structure:

- `api/` & `api/dto/` (`@NamedInterface("api")`): public facade interfaces and DTOs exposed to other modules.
- `domain/event/` (`@NamedInterface("events")`): immutable domain event records published across modules.
- `domain/entity/`, `domain/model/`, `domain/service/`: internal persistence entities, enums, and domain helpers.
- `application/service/`, `application/command/`, `application/port/`: use-case orchestration and outbound ports.
- `infrastructure/repository/`, `infrastructure/adapter/`: Spring Data JPA repositories and external adapters (local disk storage, S3 placeholder, logging email sender).
- `web/controller/`, `web/request/`, `web/response/`, `web/mapper/`: versioned REST APIs (`/api/v1/**`) and MapStruct mappers.

### Cross-Cutting Concerns (`shared`)
Marked `@ApplicationModule(type = Type.OPEN)` so all modules can reuse:
- Stateless JWT security filter chain & RBAC/permission method security
- Uniform `ApiResponse<T>` envelope & `GlobalExceptionHandler`
- Correlation ID MDC filter (`X-Correlation-Id`) & structured JSON logging in non-local profiles
- Micrometer + Prometheus observability & Spring Boot Actuator probes
- Redis cache configuration with per-cache TTLs
- Optional RabbitMQ topic exchange topology (`app.messaging.rabbitmq.enabled=true`)

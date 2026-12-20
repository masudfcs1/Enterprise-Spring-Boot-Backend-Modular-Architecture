# Development Guide

## Prerequisites
- **Java 21 LTS** (Eclipse Temurin recommended)
- **Maven 3.9+** (or included `./mvnw` / `mvnw.cmd`)
- **Node.js 20.9+ LTS** (for Prisma CLI tooling only)
- **Docker & Docker Compose** (for PostgreSQL, Redis, optional RabbitMQ, and Testcontainers)

## Common Commands

### Prisma CLI
```bash
npm run prisma:validate
npm run prisma:format
npm run prisma:migrate:dev -- --name <name>
npm run prisma:migrate:deploy
npm run prisma:migrate:status
```

### Maven / Spring Boot
```bash
./mvnw clean compile
./mvnw test
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

### Docker Compose
```bash
# Core backing services
docker compose up -d postgres redis

# Optional RabbitMQ broker
docker compose --profile messaging up -d rabbitmq

# Apply Prisma migrations via container
docker compose --profile migrate run --rm prisma-migrate

# Build & run backend container
docker compose up -d --build backend
```

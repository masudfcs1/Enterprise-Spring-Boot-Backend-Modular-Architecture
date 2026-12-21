# Enterprise Platform Backend (Modular Monolith + Prisma Migrate)

Production-ready enterprise backend built with **Java 21**, **Spring Boot 3.4**, **Spring Modulith 1.3**, **Spring Security (JWT + Refresh Rotation)**, **Spring Data JPA / Hibernate**, **Redis**, optional **RabbitMQ**, and **Prisma ORM tooling** (schema definition and migrations only — no Node.js runtime server).

## Key Architectural Rule

- **Prisma CLI** is the single source of truth for PostgreSQL schema definitions and migrations (`database/prisma/`).
- **Spring Boot / Hibernate** performs all runtime database access with `hibernate.hbm2ddl.auto=validate` — Hibernate **never** generates or modifies DDL.
- Flyway and Liquibase are explicitly disabled.
- No Prisma Client runs inside Java, and no separate Node.js backend exists...

## Prerequisites

- **Java 21 LTS** (e.g., Eclipse Temurin 21)
- **Node.js 20.9+ LTS** & **npm** (used for Prisma CLI only)
- **Docker & Docker Compose** (for local PostgreSQL/Redis, optional RabbitMQ, and Testcontainers)
- **PostgreSQL 16** (either local via Docker Compose or hosted such as **Neon**)

## Modules

| Module | Package | Responsibility |
| --- | --- | --- |
| Shared Kernel | `shared` | Security/JWT, Redis cache config, OpenAPI, global errors, pagination, correlation IDs, metrics |
| Identity | `identity` | Registration, login, lockout, JWT access tokens, refresh token rotation + reuse detection, email verification, password reset, RBAC |
| User | `user` | User profiles, settings, lifecycle (event-driven provisioning on registration) |
| Organization | `organization` | Multi-tenant organizations, memberships, tenant-level role checks (`OWNER`/`ADMIN`/`MEMBER`/`VIEWER`) |
| Notification | `notification` | In-app and email notifications, preferences, event listeners |
| File | `file` | File upload/download, SHA-256 metadata, `StorageProviderPort` (local disk implemented, S3-ready adapter) |
| Audit | `audit` | Immutable security, auth, organization, and file audit logs via domain events |

---

## Setup Guide

### 1. Configure Environment Variables

Copy `.env.example` to `.env`:

**Windows (PowerShell):**
```powershell
Copy-Item .env.example .env
```

**macOS / Linux:**
```bash
cp .env.example .env
```

---

### 2. Choose Your PostgreSQL Database

#### Option A: Local PostgreSQL & Redis (Docker Compose)
```bash
docker compose up -d postgres redis
```

Keep the default local values in `.env`:
```env
DB_HOST=localhost
DB_PORT=5432
DB_NAME=enterprise_platform
DB_USER=platform_user
DB_PASSWORD=change_me_in_production
DATABASE_URL="postgresql://platform_user:change_me_in_production@localhost:5432/enterprise_platform?schema=public"
```

#### Option B: Hosted PostgreSQL (e.g., Neon)
Set **both** `DATABASE_URL` (used by Prisma CLI) and `DB_*` (used by Spring Boot) in `.env` so both tools point to the same database:

```env
DB_HOST=<your-neon-host>.aws.neon.tech
DB_PORT=5432
DB_NAME=neondb
DB_USER=<your-db-user>
DB_PASSWORD=<your-db-password>
DATABASE_URL="postgresql://<your-db-user>:<your-db-password>@<your-neon-host>.aws.neon.tech/neondb?sslmode=require&channel_binding=require"
```

> **Note:** Never commit `.env` to Git. Keep real credentials out of `README.md`, `application*.yml`, and source control.

---

### 3. Install Prisma CLI & Apply Database Migrations

```bash
npm install
npm run prisma:validate
npm run prisma:migrate:deploy
npm run prisma:migrate:status
```

Other useful Prisma scripts:

| Command | Purpose |
| --- | --- |
| `npm run prisma:format` | Format all `.prisma` schema files |
| `npm run prisma:migrate:dev -- --name <name>` | Create & apply a new migration (local dev only) |
| `npm run prisma:migrate:create -- --name <name>` | Create a migration SQL file without applying it |
| `npm run prisma:migrate:deploy` | Apply committed migrations (staging/prod/CI & Neon) |
| `npm run prisma:migrate:status` | Check migration status against the target database |
| `npm run prisma:studio` | Open Prisma Studio to inspect tables locally |

> **Rule:** Never run `prisma migrate dev` in staging or production. Always use `prisma migrate deploy`.

---

### 4. Build & Run Spring Boot

**Windows (PowerShell):**
```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

**macOS / Linux:**
```bash
./mvnw clean test
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

**Docker Compose (Full Stack):**
```bash
# Optional: run Prisma migrations via container
docker compose --profile migrate run --rm prisma-migrate

# Optional: start RabbitMQ broker
docker compose --profile messaging up -d rabbitmq

# Build & start the Spring Boot backend container
docker compose up -d --build backend
```

---

### 5. Useful URLs (Local / Non-Prod)

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`
- **Health Check:** `http://localhost:8080/actuator/health`
- **Prometheus Metrics (Admin):** `http://localhost:8080/actuator/prometheus`
- **Spring Modulith Info (Admin):** `http://localhost:8080/actuator/modulith`

## Core API Routes (`/api/v1`)

- **Auth:** `/api/v1/auth/{register,login,refresh,logout,verify-email,password-reset/request,password-reset/confirm,me}`
- **Users:** `/api/v1/users` & `/api/v1/users/me{/settings}`
- **Organizations:** `/api/v1/organizations` & `/api/v1/organizations/{id}/members`
- **Notifications:** `/api/v1/notifications`, `/unread-count`, `/{id}/read`, `/preferences`
- **Files:** `/api/v1/files`, `/{id}`, `/{id}/download`
- **Audit:** `/api/v1/audit`

## Documentation

- [Architecture](docs/architecture.md)
- [Module Dependencies](docs/module-dependencies.md)
- [Database Design](docs/database-design.md)
- [Prisma Integration Guide](docs/prisma-guide.md)
- [API Guidelines](docs/api-guidelines.md)
- [Development Guide](docs/development-guide.md)

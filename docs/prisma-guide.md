# Prisma Integration Guide

## Responsibilities Split
- **Prisma CLI (Node.js LTS, dev/CI tool only)**: Schema definition (`database/prisma/`), formatting, validation, migration generation, migration deployment, and migration history.
- **Java Spring Boot (Runtime)**: HikariCP pooling, Spring Data JPA repositories, Hibernate entity management (`hbm2ddl.auto=validate`), transactions, business logic.

## Schema Layout
```text
database/prisma/
├── schema.prisma           # Generator + PostgreSQL datasource
├── prisma.config.ts        # Multi-file schema & migrations path config
├── models/
│   ├── identity.prisma
│   ├── user.prisma
│   ├── organization.prisma
│   ├── notification.prisma
│   ├── file.prisma
│   ├── audit.prisma
│   └── modulith.prisma
└── migrations/
    ├── migration_lock.toml
    ├── 20261220000000_init/migration.sql
    └── 20261220000001_seed_rbac/migration.sql
```

## Synchronization Workflow
1. Edit the relevant domain file under `database/prisma/models/*.prisma`.
2. Format & validate:
   ```bash
   npm run prisma:format
   npm run prisma:validate
   ```
3. Generate migration locally:
   ```bash
   npm run prisma:migrate:dev -- --name describe_change
   ```
4. Update the matching Java `*Entity.java` (`@Table`, `@Column`, `@Enumerated` + `@JdbcTypeCode(SqlTypes.NAMED_ENUM)`).
5. Run automated verification:
   - `PrismaJpaSchemaConsistencyTest` checks every `@Entity` table & column name against Prisma schema files.
   - `PostgresPrismaIntegrationTest` applies Prisma SQL to a real PostgreSQL 16 Testcontainer and boots Spring Boot with `ddl-auto=validate`.
6. Deploy in staging/production via CI/CD:
   ```bash
   npm run prisma:migrate:deploy
   ```
   **Never** run `prisma migrate dev` in staging or production.

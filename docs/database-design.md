# Database Design

PostgreSQL 16 is used with explicit snake_case table/column mappings, UUID primary keys, `TIMESTAMPTZ(6)` UTC timestamps, native PostgreSQL enums, and targeted indexes.

## Domain Tables

| Module | Tables | Notes |
| --- | --- | --- |
| `identity` | `users`, `roles`, `permissions`, `user_roles`, `role_permissions`, `refresh_tokens`, `email_verification_tokens`, `password_reset_tokens` | Refresh tokens store SHA-256 hashes and `token_family` UUIDs for rotation reuse detection. |
| `user` | `user_profiles`, `user_settings` | Logical UUID `user_id` reference to `identity.users`. |
| `organization` | `organizations`, `organization_members` | Unique `(organization_id, user_id)` constraint; role enum `OWNER/ADMIN/MEMBER/VIEWER`. |
| `notification` | `notifications`, `notification_preferences` | Unique `(user_id, type, channel)` preference constraint. |
| `file` | `file_metadata` | Stores SHA-256 checksum, provider enum (`LOCAL`/`S3`), soft-delete status. |
| `audit` | `audit_logs` | Append-only activity & security log indexed by actor, org, entity, and category. |
| `modulith` | `event_publication` | Spring Modulith transactional event publication registry (auto-DDL disabled). |

## Native Enum Alignment
Prisma creates PostgreSQL native enum types (`user_status`, `profile_status`, `organization_status`, `organization_role`, `membership_status`, `notification_channel`, `notification_status`, `notification_type`, `storage_provider`, `file_status`, `audit_category`).

Corresponding JPA fields annotate:
```java
@Enumerated(EnumType.STRING)
@JdbcTypeCode(SqlTypes.NAMED_ENUM)
@Column(name = "status", nullable = false, columnDefinition = "user_status")
```
This guarantees exact type matching under Hibernate 6 `ddl-auto=validate`.

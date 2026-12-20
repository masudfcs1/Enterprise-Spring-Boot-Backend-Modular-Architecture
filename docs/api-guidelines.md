# API Guidelines

## Versioning & Base Paths
All REST endpoints live under `/api/v1/`:
- `/api/v1/auth` — register, login, refresh, logout, verify-email, password-reset, me, role assignment
- `/api/v1/users` — profile and settings management, paginated user directory
- `/api/v1/organizations` — tenant creation, updates, archiving, membership & role management
- `/api/v1/notifications` — notification inbox, unread count, mark read, preferences
- `/api/v1/files` — multipart upload, metadata, download, soft delete
- `/api/v1/audit` — filtered audit log query (`audit:read`, `ROLE_ADMIN`, `ROLE_AUDITOR`)

## Response Envelope
All JSON endpoints return `ApiResponse<T>`:
```json
{
  "success": true,
  "data": {},
  "correlationId": "b8c4...",
  "timestamp": "2026-12-20T12:00:00Z"
}
```
Errors return `success: false` with structured `error: { code, message, path, violations[] }` mapped by `GlobalExceptionHandler`.

## Pagination & Sorting
List endpoints accept `page` (0-indexed), `size` (max 100), `sortBy` (allow-listed per controller), and `direction` (`asc`/`desc`), returning `PageResponse<T>`.

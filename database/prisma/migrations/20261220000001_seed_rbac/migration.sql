-- =============================================================================
-- Seed Baseline System Roles & Permissions (Idempotent)
-- =============================================================================

INSERT INTO "roles" ("id", "code", "name", "description", "system_role")
VALUES
    ('00000000-0000-0000-0000-000000000001', 'ROLE_USER',  'Standard User',  'Default authenticated platform user', true),
    ('00000000-0000-0000-0000-000000000002', 'ROLE_ADMIN', 'Platform Admin', 'Full administrative access across modules', true),
    ('00000000-0000-0000-0000-000000000003', 'ROLE_AUDITOR', 'Auditor',      'Read-only access to security and audit logs', true)
ON CONFLICT ("code") DO NOTHING;

INSERT INTO "permissions" ("id", "code", "name", "description", "module")
VALUES
    ('00000000-0000-0000-0001-000000000001', 'user:read',           'Read Users',           'View user profiles',                   'user'),
    ('00000000-0000-0000-0001-000000000002', 'user:write',          'Write Users',          'Update user profiles and settings',    'user'),
    ('00000000-0000-0000-0001-000000000003', 'org:read',            'Read Organizations',   'View organization details',            'organization'),
    ('00000000-0000-0000-0001-000000000004', 'org:write',           'Write Organizations',  'Create/update organizations',          'organization'),
    ('00000000-0000-0000-0001-000000000005', 'org:manage_members',  'Manage Org Members',   'Add, update, or remove org members',   'organization'),
    ('00000000-0000-0000-0001-000000000006', 'notification:read',   'Read Notifications',   'Read user notifications',              'notification'),
    ('00000000-0000-0000-0001-000000000007', 'notification:write',  'Write Notifications',  'Manage notification preferences',      'notification'),
    ('00000000-0000-0000-0001-000000000008', 'file:read',           'Read Files',           'Download and inspect file metadata',   'file'),
    ('00000000-0000-0000-0001-000000000009', 'file:write',          'Write Files',          'Upload and delete files',              'file'),
    ('00000000-0000-0000-0001-000000000010', 'audit:read',          'Read Audit Logs',      'Query audit and security logs',        'audit'),
    ('00000000-0000-0000-0001-000000000011', 'identity:manage',     'Manage Identity',      'Assign roles and manage accounts',     'identity')
ON CONFLICT ("code") DO NOTHING;

-- ROLE_USER permissions
INSERT INTO "role_permissions" ("role_id", "permission_id")
SELECT '00000000-0000-0000-0000-000000000001', p."id"
FROM "permissions" p
WHERE p."code" IN ('user:read', 'user:write', 'org:read', 'org:write', 'notification:read', 'notification:write', 'file:read', 'file:write')
ON CONFLICT DO NOTHING;

-- ROLE_ADMIN gets all permissions
INSERT INTO "role_permissions" ("role_id", "permission_id")
SELECT '00000000-0000-0000-0000-000000000002', p."id"
FROM "permissions" p
ON CONFLICT DO NOTHING;

-- ROLE_AUDITOR gets audit:read and user:read / org:read
INSERT INTO "role_permissions" ("role_id", "permission_id")
SELECT '00000000-0000-0000-0000-000000000003', p."id"
FROM "permissions" p
WHERE p."code" IN ('audit:read', 'user:read', 'org:read')
ON CONFLICT DO NOTHING;

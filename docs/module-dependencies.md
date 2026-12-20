# Module Dependencies

Dependencies are strictly acyclic (DAG) and verified automatically by `ModularityArchitectureTest` via `ApplicationModules.of(PlatformApplication.class).verify()`.

```mermaid
flowchart TD
    shared["shared (OPEN Kernel)"]
    identity["identity"]
    user["user"]
    organization["organization"]
    notification["notification"]
    file["file"]
    audit["audit"]

    identity --> shared
    user --> shared
    user -->|api, events| identity
    organization --> shared
    organization -->|api| identity
    notification --> shared
    notification -->|api, events| identity
    notification -->|events| organization
    file --> shared
    file -->|api| identity
    file -->|api| organization
    audit --> shared
    audit -->|events| identity
    audit -->|events| organization
    audit -->|events| file
```

## Communication Rules
1. Modules **never** inject another module's JPA repository or reference its `@Entity` classes.
2. Synchronous queries cross boundaries exclusively through `@NamedInterface("api")` facades (`IdentityFacade`, `OrganizationFacade`, etc.).
3. State-change reactions cross boundaries via Spring Modulith `@ApplicationModuleListener` consuming immutable event records in `domain/event/`.
4. Cross-module database links store logical `UUID` columns (no cross-module JPA `@ManyToOne` mappings).

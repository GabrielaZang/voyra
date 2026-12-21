# AI Coding Guidelines

## Purpose
This document defines the collaboration rules between the Voyra project and AI coding assistants. It applies to all AI coding tools used in the project and is not tied to a specific IDE, client, or platform.

This document belongs to `docs/03-development-standards/`. It defines AI collaboration behavior, permission boundaries, conflict handling, and execution boundaries. General coding rules, architecture decisions, high-risk logic, logging rules, and CI/CD rules are not duplicated here.

### Authoritative Sources
- Logging and tracing: `docs/02-architecture/07-logging-tracing.md`
- High-risk logic: `docs/02-architecture/08-high-risk-logic.md`
- General coding rules: `docs/02-architecture/09-coding-rules.md`
- CI/CD and deployment: `docs/02-architecture/10-ci-cd-deployment.md`
- Cache strategy: `docs/02-architecture/11-cache-strategy.md`
- Test engineering baseline: `docs/03-development-standards/02-engineering-baseline.md`
- Product business rules: `docs/01-product/`
- Architecture documents and module contracts: `docs/02-architecture/`

## Changes the AI May Make Directly
Within a task explicitly assigned by a human, the AI coding assistant may make the following changes directly without confirmation for each individual change:

- Modify existing business code explicitly required by the task, including Controllers, Services, Mappers, frontend pages, and components.
- Modify existing unit tests directly related to the current task.
- Correct comments without changing their meaning, including typos, word order, and redundant wording. The business meaning, constraints, or design rationale must not change.
- Make internal type adjustments that do not change field names, field types, nullability, enum definitions, or the overall data structure, such as local variable type declarations and local type inference.
- Perform local code cleanup that does not change runtime behavior, including extracting local variables, splitting methods, and organizing code structure.

Guiding Principle: do not expand the scope of the task, change business semantics, touch contracts, or modify configuration.

## Changes Requiring Human Confirmation
For the following operations, the AI must present a proposed change, its impact, and associated risks before execution, and must not proceed without approval.

If it is unclear whether a change would alter business semantics, a data contract, or the meaning of configuration, follow this section and obtain confirmation before proceeding.

### File Creation
- The AI must not independently decide to create any business code, test, configuration, constant, enum, or shared component file.
- When creating a file is necessary, the AI must explain its path, responsibility, necessity, and relationship to existing files and architecture documents.
- If the task explicitly specifies both the file name and its purpose, the file is considered approved. If implementation changes its responsibility or structure, confirmation must be obtained again.

### Semantic Comments, Types, and Structures
- Changing comments that describe business conditions, state meanings, interface semantics, or design rationale requires confirmation.
- Changing Request/Response classes, entities, enums, interface fields, nullability, data structures, or contract fields requires confirmation.
- When an interface, event, or data structure changes, the corresponding contract under `docs/02-architecture/03-module-contract/` must be checked.

### Dependency Changes
- The AI must not add project dependencies, utility libraries, or third-party components.
- The AI must not upgrade, downgrade, or modify existing dependency versions.
- The AI must not change dependency scopes or transitive dependency configuration.
- Libraries already declared in the project dependency list may be used in the current task, following the existing conventions in `docs/02-architecture/09-coding-rules.md`.

### Configuration, Engineering, and Architecture Changes
- Modifying `pom.xml`, frontend dependency manifests, environment configuration, YAML files, Nacos configuration, or gateway routes.
- Modifying architecture documents or contract files under `docs/02-architecture/`.
- Modifying CI/CD, image, deployment, rollback, or engineering script configuration.
- Writing database table structures, fields, indexes, or migration scripts.

### High-Risk Business and Cross-Module Changes
- Changing authentication flows, frontend route guards, or backend interface interception rules.
- Changing MQ event names, message structures, producer and consumer semantics, or consumption logic.
- Changing cache key structure, cached content, TTL, or update and invalidation strategies.
- Changing the project's unified response structure, error response format, or status-code semantics.
- Adding or modifying Feign calls, cross-service table reads, or cross-module dependencies.
- Changing demo data reset rules or runtime data cleanup logic.

## Handling Conflicts Between Requirements and Finalized Documents
The AI Coding Boundaries in `09-coding-rules.md` require the AI to stop and report when it encounters a conflict. This section expands that requirement into a complete handling process.

- When the current requirement conflicts with a product document, architecture document, or high-risk rule, the AI must list every difference explicitly.
- The AI must not select one rule on its own, compromise between rules, or bypass documented constraints to implement the feature.
- Before the conflict is resolved through human confirmation, the related development must pause, and conflicting code must not be written.
- The AI must not modify finalized product or architecture documents to eliminate the conflict.
- The final implementation follows the human-confirmed decision. If that decision changes a finalized rule, the corresponding formal document must be updated.

## Handling Ambiguous Requirements
- When business rules are missing, a scenario is undefined, a boundary is unclear, or the requirement is incomplete, the AI must ask specific questions and identify which rule is missing and what possible interpretations exist.
- The AI must not infer business rules, define custom boundaries, or add product logic on its own.
- The AI must not use a TODO as a placeholder and continue implementing according to its own interpretation.
- Implement only the parts that are already explicit and unambiguous. Pause on uncertain parts and wait for the missing rules to be defined.

## AI Execution Boundaries
Beyond the collaboration boundaries defined in this document, code generated by the AI must follow the authoritative specifications below. Their detailed rules are not duplicated here:

- Layering, naming, dependency injection, transactions, MyBatis, exception handling, and basic logging rules: follow `09-coding-rules.md`.
- Idempotency, retries, compensation, MQ consumption failures, unique-index conflicts, and cross-service consistency: follow `08-high-risk-logic.md`.
- TraceId, MDC, log masking, and exception stack-trace output: follow `07-logging-tracing.md`.
- Cache selection, key naming, TTL, serialization, update and invalidation, cache-database consistency, and risk protection: follow `11-cache-strategy.md`.

### Collaboration-Specific Constraints
- The AI must not expand the business implementation scope, add undefined features, or relax the locked V1.0 business boundaries.
- The AI must not modify module contracts, event semantics, or request and response structures to fit the implementation.
- The complete rules for test assertions, failure cases, and test behavior protection are defined in `docs/03-development-standards/02-engineering-baseline.md`.
- The boundaries for cross-service fallbacks, default data, compensation tasks, scheduled scans, and automatic replay follow the AI Coding Boundaries in `09-coding-rules.md` and `08-high-risk-logic.md`.
- The rules for constants and magic values follow the Code Organization section of `09-coding-rules.md`.

## Command Execution and Environment Operations
### Allowed Directly
- Running project compilation, static checks, and unit tests.
- Viewing logs, process status, Git status, and file diffs.
- Starting local services, observing runtime status, and performing basic interface self-tests.

### Prohibited
- Modifying system environment variables, global tool configuration, server configuration, or shared service state.
- Executing structural database changes, destructive scripts, or batch data cleanup against a real database.
- Building images, pushing images, deploying, rolling back, or modifying pipeline configuration.

### Allowed After Confirmation
- Adding local temporary test data or modifying uncommitted debug configuration.
- Restarting local services, performing limited local data cleanup, or running temporary debug scripts.
- The AI must first explain the scope, impact, and risks of these operations and wait for human confirmation.

## General Terminology
- This document and the project's formal specifications are not tied to a specific AI tool and do not hardcode tool-specific configuration file names.
- Use general terms such as "AI coding assistant", "AI collaboration rules", and "AI rules file".
- Local rule files for individual tools are only a lightweight enforcement mechanism for necessary hard constraints.
- Formal documents are the sole authoritative source. When rules change, update the formal document first and then synchronize the tool configuration.

## Execution Priority
- Real-time human instructions (highest)
- Finalized product documents (`docs/01-product/`) and module contracts (`docs/02-architecture/03-module-contract/`)
- Engineering-level authoritative specifications: 07, 08, 09, 10, and 11
- This document
- AI default implementation logic (lowest, fallback only)

If a human-confirmed decision changes a finalized rule, the corresponding formal document must be updated so that conversation-level decisions do not diverge from the formal specification.